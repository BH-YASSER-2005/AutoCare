package tn.isim.autocare.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;

import tn.isim.autocare.data.repository.AuthRepository;
import tn.isim.autocare.util.Prefs;


public class AuthViewModel extends AndroidViewModel {
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();

    private final AuthRepository repo;
    private final MutableLiveData<AuthRepository.Result> result = new MutableLiveData<>();
    private final MutableLiveData<Boolean> busy = new MutableLiveData<>(false);

    public AuthViewModel(@NonNull Application app) {
        super(app);
        repo = new AuthRepository(app);
    }

    public LiveData<AuthRepository.Result> getResult() {
        return result;
    }

    public LiveData<Boolean> getBusy() {
        return busy;
    }

    public void signUp(String name, String email, String password) {
        run(() -> repo.signUp(name, email, password));
    }

    public void login(String email, String password) {
        run(() -> repo.login(email, password));
    }

    private void run(Supplier<AuthRepository.Result> action) {
        if (Boolean.TRUE.equals(busy.getValue())) return;
        busy.setValue(true);
        IO.execute(() -> {
            AuthRepository.Result r = action.get();
            // The home screen greeting uses the account name.
            if (r == AuthRepository.Result.SUCCESS) {
                new Prefs(getApplication()).setUserName(repo.currentName());
            }
            busy.postValue(false);
            result.postValue(r);
        });
    }
}
