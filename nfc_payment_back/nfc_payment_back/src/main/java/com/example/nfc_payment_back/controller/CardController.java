package com.example.nfc_payment_back.controller;

// DTOs, Models, Repositoriesのインポート（ご自身のパッケージ名に合わせる）
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.transaction.annotation.Transactional; // リクエストボディのバリデーション用
import org.springframework.web.bind.annotation.CrossOrigin; // 自動インジェクション用
import org.springframework.web.bind.annotation.PostMapping; // HTTPステータスコード用
import org.springframework.web.bind.annotation.RequestBody; // HTTPレスポンス用
import org.springframework.web.bind.annotation.RequestMapping; // WebSocket通知用
import org.springframework.web.bind.annotation.RestController; // トランザクション管理用

import com.example.nfc_payment_back.dto.CardRegisterInitiateRequest; // RESTful API関連のアノテーション
import com.example.nfc_payment_back.dto.CardRegisterInitiateResponse; // 金額を正確に扱うため
import com.example.nfc_payment_back.dto.CardRegisterNotification; // 日時を扱うため
import com.example.nfc_payment_back.dto.CardRegisterScannedRequest; // Nullableな値を扱うため
import com.example.nfc_payment_back.model.Card; // ユニークなID生成用
import com.example.nfc_payment_back.model.RegistrationSession;
import com.example.nfc_payment_back.repository.CardRepository;
import com.example.nfc_payment_back.repository.RegistrationSessionRepository;

import jakarta.validation.Valid;

@RestController // このクラスがRESTful APIのコントローラーであることを示す
@RequestMapping("/api/card") // このコントローラーの全てのエンドポイントのベースパス
@CrossOrigin(origins = "http://localhost:3000") // Next.jsフロントエンドからのCORSリクエストを許可
public class CardController {

    @Autowired // Springが自動で依存オブジェクトを注入する
    private CardRepository cardRepository;

    @Autowired
    private RegistrationSessionRepository registrationSessionRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate; // WebSocketでメッセージを送信するためのテンプレート

    // 初期残高の固定値 (ユーザーは登録時に入力しない)
    private static final BigDecimal INITIAL_BALANCE = BigDecimal.ZERO; // 0円を設定

    /**
     * NFCカード登録の開始エンドポイント。
     * フロントエンドからカード名、メールアドレス、利用規約同意を受け取り、登録セッションを開始します。
     * メール認証ステップは含みません。
     *
     * @param request カード登録開始リクエスト (カード名、メールアドレス、利用規約同意を含む)
     * @return 登録セッションID、ステータス、メッセージ
     */
    @PostMapping("/register/initiate")
    @Transactional // このメソッド内のDB操作を全て成功させるか、全て失敗させるかを保証
    public ResponseEntity<CardRegisterInitiateResponse> initiateCardRegistration(
            @Valid @RequestBody CardRegisterInitiateRequest request) {

        // 利用規約への同意は必須。同意がない場合はエラーを返す。
        if (request.getAgreedToTerms() == null || !request.getAgreedToTerms()) {
            return new ResponseEntity<>(
                    new CardRegisterInitiateResponse(null, "FAILED", "利用規約への同意が必要です。"),
                    HttpStatus.BAD_REQUEST);
        }

        String registrationId = UUID.randomUUID().toString(); // グローバルに一意な登録セッションIDを生成

        // 新しいRegistrationSessionを作成し、DBに保存
        RegistrationSession session = new RegistrationSession();
        session.setRegistrationId(registrationId);
        session.setCardName(request.getCardName());
        session.setEmail(request.getEmail());
        session.setStatus("PENDING"); // ステータスを「保留中」に設定
        // UIDはNFCカードがスキャンされるまで不明なので設定しない
        // createdAt は RegistrationSession モデルの @PrePersist で自動設定されるはず
        // expiresAt も RegistrationSession モデルのコンストラクタで自動設定されるはず

        registrationSessionRepository.save(session); // セッション情報をデータベースに保存

        // フロントエンドに生成された登録IDを返す
        return ResponseEntity.ok(
                new CardRegisterInitiateResponse(registrationId, "PENDING", "NFCリーダーにカードをかざしてください。"));
    }

    /**
     * NFCカードがスキャンされたことを通知するエンドポイント。
     * NFCリーダー連携アプリケーションから登録IDとUIDを受け取り、カード登録を完了させます。
     *
     * @param request NFCスキャンされた情報 (登録ID、カードUIDを含む)
     * @return 処理結果を示す文字列
     */
    @PostMapping("/register/scanned")
    @Transactional
    public ResponseEntity<String> cardScanned(@Valid @RequestBody CardRegisterScannedRequest request) {
        Optional<RegistrationSession> optionalSession = registrationSessionRepository.findById(request.getRegistrationId());

        // 登録セッションが見つからない場合
        if (optionalSession.isEmpty()) {
            // WebSocketでフロントエンドに通知 (もし該当セッションが購読されていれば)
            messagingTemplate.convertAndSend("/topic/card-registration/" + request.getRegistrationId(),
                    new CardRegisterNotification(request.getRegistrationId(), "FAILED", "登録セッションが見つかりません。", null, null, null, null));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Registration session not found.");
        }

        RegistrationSession session = optionalSession.get();

        // ★追加: セッションが期限切れでないかチェック★
        // ここで LocalDateTime を使用
        if (session.getExpiresAt().isBefore(LocalDateTime.now())) {
            session.setStatus("EXPIRED"); // 期限切れに更新
            registrationSessionRepository.save(session);
            messagingTemplate.convertAndSend("/topic/card-registration/" + request.getRegistrationId(),
                    new CardRegisterNotification(request.getRegistrationId(), "FAILED", "登録セッションの有効期限が切れました。再度登録を開始してください。", null, session.getCardName(), session.getEmail(), null));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Registration session expired.");
        }

        // ★修正: PENDING状態のみを許可するチェック★
        // "CARD_SCANNED"のような中間状態を追加する場合、より厳密にチェック
        if (!"PENDING".equals(session.getStatus())) {
            // "SUCCESS", "FAILED", "EXPIRED", "CANCELLED" の場合は処理済みとみなす
            messagingTemplate.convertAndSend("/topic/card-registration/" + request.getRegistrationId(),
                    new CardRegisterNotification(request.getRegistrationId(), "FAILED", "この登録セッションは既に処理済みか、無効な状態です。", null, session.getCardName(), session.getEmail(), null));
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Registration session already processed or invalid state.");
        }

        // UIDが既に登録済みかチェック (既存のロジック)
        if (cardRepository.findByUid(request.getUid()).isPresent()) {
            session.setStatus("FAILED");
            session.setUid(request.getUid());
            registrationSessionRepository.save(session);
            messagingTemplate.convertAndSend("/topic/card-registration/" + request.getRegistrationId(),
                    new CardRegisterNotification(request.getRegistrationId(), "FAILED", "このカードは既に登録されています。", request.getUid(), session.getCardName(), session.getEmail(), null));
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Card with this UID already exists.");
        }

        // 新しいカードを登録 (UID、固定残高、セッションのカード名、メールアドレスを使用)
        Card newCard = new Card(request.getUid(), INITIAL_BALANCE, session.getCardName(), session.getEmail());
        cardRepository.save(newCard); // DBに新しいCardレコードを保存

        session.setStatus("SUCCESS"); // セッションステータスを成功に更新
        session.setUid(request.getUid());
        registrationSessionRepository.save(session); // 登録セッションのステータスとUIDを更新

        // フロントエンドに成功を通知 (WebSocket経由)
        messagingTemplate.convertAndSend("/topic/card-registration/" + request.getRegistrationId(),
                new CardRegisterNotification(request.getRegistrationId(), "SUCCESS", "NFCカードが正常に登録されました。", request.getUid(), session.getCardName(), session.getEmail(), INITIAL_BALANCE));

        return ResponseEntity.ok("Card registered successfully."); // HTTP 200 OK
    }
}