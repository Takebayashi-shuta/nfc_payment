package com.example.nfc_reader_client;

import com.example.nfc_reader_client.dto.NfcScannedRequest;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

import javax.smartcardio.*;

public class NfcReaderApp {

    // Spring BootバックエンドのURL。必要に応じて変更してください。
    private static final String BACKEND_BASE_URL = "http://localhost:8080/api/";

    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private static final SecureRandom random = new SecureRandom();

    public static void main(String[] args) {
        System.out.println("NFCリーダー連携アプリケーションを起動しました。");
        System.out.println("バックエンドURL: " + BACKEND_BASE_URL);

        TerminalFactory factory;
        CardTerminal terminal = null;

        try {
            factory = TerminalFactory.getDefault();
            List<CardTerminal> terminals = factory.terminals().list();

            if (terminals.isEmpty()) {
                System.err.println("エラー: NFCリーダーが見つかりませんでした。PC/SC互換リーダーが接続されているか確認してください。");
                System.err.println("または、リーダーのドライバが正しくインストールされているか確認してください。");
                return;
            }

            terminal = terminals.get(0);
            System.out.println("使用するNFCリーダー: " + terminal.getName());

        } catch (CardException e) {
            System.err.println("NFCリーダーの初期化中にエラーが発生しました: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        while (true) {
            try {
                Optional<String> pendingRegistrationId = getPendingRegistrationSession();

                if (pendingRegistrationId.isPresent()) {
                    String regId = pendingRegistrationId.get();
                    System.out.println("\n--- PENDINGの登録セッション (" + regId + ") が見つかりました ---");
                    System.out.println("NFCカードをリーダーにかざしてください...");

                    terminal.waitForCardPresent(0);
                    System.out.println("NFCカードが検出されました！");

                    Card card = null;
                    String cardUid = null;
                    try {
                        card = terminal.connect("*");
                        cardUid = getSimulatedUid();
                        System.out.println("読み取られたカードUID (シミュレーション): " + cardUid);

                        sendCardScannedNotification(regId, cardUid);

                    } catch (CardException e) {
                        System.err.println("カードの接続またはUID読み取り中にエラーが発生しました: " + e.getMessage());
                        e.printStackTrace();
                    } finally {
                        if (card != null) {
                            try {
                                card.disconnect(false);
                            } catch (CardException e) {
                                System.err.println("カード切断エラー: " + e.getMessage());
                            }
                        }
                    }
                    System.out.println("カードがリーダーから取り外されるのを待機中...");
                    terminal.waitForCardAbsent(0);
                    System.out.println("カードが取り外されました。\n");

                } else {
                    System.out.print(".");
                    Thread.sleep(2000);
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("アプリケーションが中断されました。");
                break;
            } catch (IOException | CardException e) {
                System.err.println("通信またはカード処理中にエラーが発生しました: " + e.getMessage());
                e.printStackTrace();
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    private static String getSimulatedUid() {
        String[] predefinedUids = {
            "0123456789abcdef",
            "fedcba9876543210",
            "1122334455667788",
            "aabbccddeeff0011",
            "2233445566778899",
            "ffeeddccbbaa9988"
        };
        return predefinedUids[random.nextInt(predefinedUids.length)];
    }

    private static Optional<String> getPendingRegistrationSession() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BACKEND_BASE_URL + "card/register/pending-session"))
                .GET()
                .timeout(Duration.ofSeconds(5))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            String registrationId = response.body().trim();
            System.out.println("取得したPENDINGセッションID: " + registrationId);
            return Optional.of(registrationId);
        } else if (response.statusCode() == 204) {
            return Optional.empty();
        } else {
            System.err.println("PENDINGセッション取得APIエラー: HTTP " + response.statusCode() + " - " + response.body());
            return Optional.empty();
        }
    }

    private static void sendCardScannedNotification(String registrationId, String uid) throws IOException, InterruptedException {
        NfcScannedRequest requestBody = new NfcScannedRequest(registrationId, uid);
        String jsonRequestBody = objectMapper.writeValueAsString(requestBody);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BACKEND_BASE_URL + "card/register/scanned"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonRequestBody))
                .timeout(Duration.ofSeconds(10))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            System.out.println("カードスキャン通知をバックエンドに正常に送信しました。");
        } else {
            System.err.println("カードスキャン通知APIエラー: HTTP " + response.statusCode() + " - " + response.body());
            System.err.println("レスポンスボディ: " + response.body());
        }
    }
}