package com.sambal0x.nativetest;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import javax.net.ssl.HttpsURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "SSLPinning";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Find the TextView and Button
        TextView textView = findViewById(R.id.textView);
        Button sendRequestButton = findViewById(R.id.sendRequestButton);

        // Set up the button click listener
        sendRequestButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Call the method to send the request when the button is clicked
                sendSslRequest(textView);
            }
        });
    }

    // Method to send the SSL request and update the TextView
    private void sendSslRequest(TextView textView) {
        new Thread(() -> {
            try {
                // URL to connect to
                URL url = new URL("https://example.com");

                // Open a connection to the server
                HttpsURLConnection connection = (HttpsURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.connect();

                // Get the server's certificate chain
                java.security.cert.Certificate[] serverCerts = connection.getServerCertificates();
                if (serverCerts.length > 0 && serverCerts[0] instanceof X509Certificate) {
                    X509Certificate certificate = (X509Certificate) serverCerts[0];

                    // Get the public key SHA-256 hash
                    String publicKeySHA256 = getPublicKeySHA256(certificate);

                    // Perform SSL pinning in C++
                    boolean isPinningSuccessful = pinSSL(publicKeySHA256);

                    if (isPinningSuccessful) {
                        // SSL pinning successful, read the response
                        InputStream inputStream = connection.getInputStream();
                        String response = readStream(inputStream);

                        // Update the TextView with the response (on main thread)
                        runOnUiThread(() -> textView.setText("Response:\n" + response));
                    } else {
                        // SSL pinning failed
                        runOnUiThread(() -> textView.setText("Error: SSL pinning failed!"));
                    }
                } else {
                    runOnUiThread(() -> textView.setText("Error: No valid X509Certificate found"));
                }
            } catch (Exception e) {
                Log.e(TAG, "Error during connection", e);
                runOnUiThread(() -> textView.setText("Error: " + e.getMessage()));
            }
        }).start();
    }

    // Get the public key SHA-256 hash
    private String getPublicKeySHA256(X509Certificate certificate) {
        try {
            byte[] publicKey = certificate.getPublicKey().getEncoded();
            java.security.MessageDigest sha256 = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = sha256.digest(publicKey);
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                hexString.append(String.format("%02x", b));
            }
            return hexString.toString();
        } catch (Exception e) {
            Log.e(TAG, "Error while hashing public key", e);
            return "";
        }
    }

    // Helper method to read the InputStream and convert it to a String
    private String readStream(InputStream inputStream) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            StringBuilder result = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                result.append(line).append("\n");
            }
            return result.toString();
        } catch (Exception e) {
            Log.e(TAG, "Error reading response stream", e);
            return "Error reading response stream";
        }
    }

    // Load the native library and call native method
    static {
        System.loadLibrary("nativetest");
    }

    // Declare the native method to call SSL pinning from C++
    public native boolean pinSSL(String publicKeySHA256);
}
