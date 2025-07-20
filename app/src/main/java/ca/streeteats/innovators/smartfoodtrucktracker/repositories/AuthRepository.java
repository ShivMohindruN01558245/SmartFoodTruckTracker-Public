package ca.streeteats.innovators.smartfoodtrucktracker.repositories;

import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.firebase.auth.*;
import com.google.firebase.firestore.*;

import java.util.HashMap;
import java.util.Map;

public class AuthRepository {

    private final FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public interface OnAuthCompleteListener {
        void onSuccess(DocumentSnapshot snapshot);
        void onNewUserCreated();
        void onFailure(Exception e);
    }

    public void signInWithGoogle(GoogleSignInAccount account, OnAuthCompleteListener listener) {
        AuthCredential credential = GoogleAuthProvider.getCredential(account.getIdToken(), null);
        mAuth.signInWithCredential(credential)
                .addOnSuccessListener(authResult -> {
                    String uid = mAuth.getCurrentUser().getUid();
                    db.collection("users").document(uid)
                            .get()
                            .addOnSuccessListener(document -> {
                                if (document.exists()) {
                                    listener.onSuccess(document);
                                } else {
                                    Map<String, Object> userData = new HashMap<>();
                                    userData.put("email", account.getEmail());
                                    userData.put("role", "customer");
                                    userData.put("hasCustomerAccess", false);

                                    db.collection("users").document(uid).set(userData)
                                            .addOnSuccessListener(aVoid -> listener.onNewUserCreated())
                                            .addOnFailureListener(listener::onFailure);
                                }
                            }).addOnFailureListener(listener::onFailure);
                })
                .addOnFailureListener(listener::onFailure);
    }
}
