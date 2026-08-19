package com.example.linearlayout2.viewmodel;

import android.app.Activity;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.linearlayout2.data.AuthRepository;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthProvider;

public class AuthViewModel extends ViewModel {
    private final AuthRepository repository;
    private final MutableLiveData<AuthResult> authResult = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> userRole = new MutableLiveData<>();
    
    private final MutableLiveData<String> verificationId = new MutableLiveData<>();
    private final MutableLiveData<Boolean> codeSent = new MutableLiveData<>(false);

    public AuthViewModel() {
        this.repository = new AuthRepository();
    }

    public LiveData<AuthResult> getAuthResult() { return authResult; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getUserRole() { return userRole; }
    public LiveData<String> getVerificationId() { return verificationId; }
    public LiveData<Boolean> getCodeSent() { return codeSent; }

    public boolean isUserLoggedIn() {
        return repository.isUserLoggedIn();
    }

    public void signUp(String email, String password) {
        isLoading.setValue(true);
        repository.signUp(email, password).addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                String uid = task.getResult().getUser().getUid();
                repository.createUserProfile(uid, email).addOnCompleteListener(dbTask -> {
                    isLoading.setValue(false);
                    if (dbTask.isSuccessful()) {
                        authResult.setValue(task.getResult());
                    } else {
                        errorMessage.setValue("User created but profile setup failed");
                    }
                });
            } else {
                isLoading.setValue(false);
                errorMessage.setValue(task.getException() != null ? task.getException().getMessage() : "Signup failed");
            }
        });
    }

    public void signIn(String email, String password) {
        isLoading.setValue(true);
        repository.signIn(email, password).addOnCompleteListener(task -> {
            isLoading.setValue(false);
            if (task.isSuccessful()) {
                authResult.setValue(task.getResult());
            } else {
                errorMessage.setValue(task.getException() != null ? task.getException().getMessage() : "Signin failed");
            }
        });
    }

    public void sendVerificationCode(String phoneNumber, Activity activity) {
        isLoading.setValue(true);
        repository.verifyPhoneNumber(phoneNumber, activity, new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            @Override
            public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {
                // Auto-verification or instant validation
                isLoading.setValue(false);
                signInWithCredential(credential);
            }

            @Override
            public void onVerificationFailed(@NonNull FirebaseException e) {
                isLoading.setValue(false);
                errorMessage.setValue(e.getMessage());
            }

            @Override
            public void onCodeSent(@NonNull String id, @NonNull PhoneAuthProvider.ForceResendingToken token) {
                isLoading.setValue(false);
                verificationId.setValue(id);
                codeSent.setValue(true);
            }
        });
    }

    public void verifyOtp(String id, String otp) {
        isLoading.setValue(true);
        repository.signInWithPhone(id, otp).addOnCompleteListener(task -> {
            isLoading.setValue(false);
            if (task.isSuccessful()) {
                authResult.setValue(task.getResult());
            } else {
                errorMessage.setValue(task.getException() != null ? task.getException().getMessage() : "Verification failed");
            }
        });
    }

    public void fetchUserRole() {
        String email = repository.getCurrentUserEmail();
        if ("wenwahawi@gmail.com".equalsIgnoreCase(email)) {
            userRole.setValue("Admin");
            return;
        }

        String uid = repository.getCurrentUid();
        if (uid != null) {
            repository.getUserRole(uid).addOnCompleteListener(task -> {
                if (task.isSuccessful() && task.getResult() != null) {
                    userRole.setValue(task.getResult().getString("role"));
                }
            });
        }
    }

    private void signInWithCredential(PhoneAuthCredential credential) {
        // This can be used for auto-verification if needed
    }
}
