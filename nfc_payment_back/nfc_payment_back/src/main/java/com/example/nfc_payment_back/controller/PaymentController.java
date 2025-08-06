package com.example.nfc_payment_back.controller; // パッケージ名を修正

import com.example.nfc_payment_back.dto.*; // パッケージ名を修正
import com.example.nfc_payment_back.model.Card; // パッケージ名を修正
import com.example.nfc_payment_back.model.Transaction; // パッケージ名を修正
import com.example.nfc_payment_back.repository.CardRepository; // パッケージ名を修正
import com.example.nfc_payment_back.repository.TransactionRepository; // パッケージ名を修正
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate; // WebSocket通知用
import org.springframework.transaction.annotation.Transactional; // トランザクション管理
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/payment")
@CrossOrigin(origins = "http://localhost:3000") // Next.jsのポートに合わせてCORSを許可
public class PaymentController {

    private final CardRepository cardRepository;
    private final TransactionRepository transactionRepository;
    private final SimpMessagingTemplate messagingTemplate; // WebSocket通知用のテンプレート

    public PaymentController(CardRepository cardRepository,
                             TransactionRepository transactionRepository,
                             SimpMessagingTemplate messagingTemplate) {
        this.cardRepository = cardRepository;
        this.transactionRepository = transactionRepository;
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * 決済開始リクエストを受け付け、仮のトランザクションを作成します。
     * フロントエンドから金額が送られてきます。
     */
    @PostMapping("/initiate")
    @Transactional
    public ResponseEntity<PaymentInitiateResponse> initiatePayment(@Valid @RequestBody PaymentInitiateRequest request) {
        String transactionId = UUID.randomUUID().toString();
        BigDecimal amount = request.getAmount();

        Transaction transaction = new Transaction();
        transaction.setTransactionId(transactionId);
        transaction.setAmount(amount);
        transaction.setStatus("PENDING"); // 初期ステータス
        transaction.setTransactionDate(LocalDateTime.now());
        transactionRepository.save(transaction);

        // フロントエンドにトランザクションIDを返す
        return ResponseEntity.ok(
                PaymentInitiateResponse.builder()
                        .transactionId(transactionId)
                        .status("PENDING")
                        .message("決済を開始しました。NFCカードをかざしてください。")
                        .build()
        );
    }

    /**
     * NFCリーダーからカードUIDを受け付け、決済処理を続行します。
     * このエンドポイントはNFCリーダー側Javaアプリから呼び出されます。
     */
    @PostMapping("/nfc-scanned")
    @Transactional
    public ResponseEntity<?> processNfcScanned(@Valid @RequestBody NfcScannedRequest request) {
        String transactionId = request.getTransactionId();
        String cardUid = request.getUid();

        // 1. PENDING状態のトランザクションを検索
        Transaction transaction = transactionRepository.findByTransactionId(transactionId)
                .orElse(null);

        if (transaction == null || !"PENDING".equals(transaction.getStatus())) {
            // トランザクションが見つからないか、すでに処理済みの場合
            String errorMessage = "無効なトランザクションIDまたはステータスです。";
            // WebSocketでフロントエンドにも通知（もし該当トランザクションが購読されていれば）
            messagingTemplate.convertAndSend("/topic/payment/" + transactionId,
                    PaymentResultNotification.builder()
                            .transactionId(transactionId)
                            .status("FAILED")
                            .message(errorMessage)
                            .cardUid(cardUid)
                            .build());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorMessage);
        }

        // トランザクションにUIDを紐付け、ステータスを更新
        transaction.setCardUid(cardUid);
        transaction.setStatus("CARD_SCANNED");
        transactionRepository.save(transaction);

        // WebSocketでフロントエンドにカードがスキャンされたことを通知
        messagingTemplate.convertAndSend("/topic/payment/" + transactionId,
                PaymentResultNotification.builder()
                        .transactionId(transactionId)
                        .status("CARD_SCANNED")
                        .message("NFCカードが読み取られました。決済処理中...")
                        .cardUid(cardUid)
                        .build());

        // 2. カードの検索と残高チェック、決済処理
        Card card = cardRepository.findByUid(cardUid).orElse(null);
        BigDecimal amount = transaction.getAmount();

        String status;
        String message;
        BigDecimal newBalance = null;

        if (card == null) {
            status = "FAILED";
            message = "指定されたNFCカードが見つかりません。";
        } else if (card.getBalance().compareTo(amount) < 0) {
            status = "FAILED";
            message = "残高が不足しています。現在の残高: " + card.getBalance() + "円";
            newBalance = card.getBalance(); // 残高不足の場合も現在の残高を返す
        } else {
            // 決済成功
            newBalance = card.getBalance().subtract(amount);
            card.setBalance(newBalance);
            cardRepository.save(card); // カード情報の更新

            status = "SUCCESS";
            message = "決済が成功しました！";
        }

        // 3. 取引履歴の最終更新
        transaction.setStatus(status);
        transactionRepository.save(transaction);

        // WebSocketでフロントエンドに最終結果を通知
        messagingTemplate.convertAndSend("/topic/payment/" + transactionId,
                PaymentResultNotification.builder()
                        .transactionId(transactionId)
                        .status(status)
                        .message(message)
                        .newBalance(newBalance)
                        .cardUid(cardUid)
                        .build());

        return ResponseEntity.ok("決済処理リクエストを受け付けました。");
    }

    /**
     * NFCリーダーアプリがPENDING状態のトランザクションを問い合わせるためのエンドポイント。
     * 最初に見つかったPENDINGトランザクションのIDを返す。
     */
    @GetMapping("/pending-transaction")
    public ResponseEntity<String> getPendingTransactionId() {
        Optional<Transaction> pendingTx = transactionRepository.findByStatus("PENDING").stream().findFirst();
        return pendingTx.map(transaction -> ResponseEntity.ok(transaction.getTransactionId()))
                        .orElse(ResponseEntity.noContent().build()); // PENDINGがなければ204 No Content
    }
}