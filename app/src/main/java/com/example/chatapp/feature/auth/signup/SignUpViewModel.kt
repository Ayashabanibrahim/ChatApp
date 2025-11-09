package com.example.chatapp.feature.auth.signup

import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.chatapp.data.model.User
import com.example.chatapp.data.repo.FireStoreRepositoryImp
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.firestore
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SignUpViewModel @Inject constructor(
   // private val auth: FirebaseAuth
): ViewModel() {

    val repo= FireStoreRepositoryImp()

   private var _state by mutableStateOf<SignUpState>(SignUpState.Nothing)
    val state: State<SignUpState> = derivedStateOf { _state }

    fun signUp(name:String,email: String,password:String){
        _state = SignUpState.Loading
        FirebaseAuth.getInstance().createUserWithEmailAndPassword(email,password)
            .addOnCompleteListener {task->
                if(task.isSuccessful) {
                    task.result.user?.let {
                        val ui = FirebaseAuth.getInstance().currentUser?.uid
                        val u = User(name = name, email =  email, id = ui?:"")
                        if (ui != null) {
                            Firebase
                                .firestore
                                .collection("users")
                                .document(ui)
                                .set(u)
                                .addOnSuccessListener {
                                    repo.setPlayerId(ui)
                                    _state = SignUpState.Success
                                    return@addOnSuccessListener
                                }
                        }

                        }

                    }else{
                        _state = SignUpState.Error
                    }

            }


    }
}
sealed class SignUpState{
    object Nothing:SignUpState()
    object Loading:SignUpState()
    object Success:SignUpState()
    object Error:SignUpState()
}