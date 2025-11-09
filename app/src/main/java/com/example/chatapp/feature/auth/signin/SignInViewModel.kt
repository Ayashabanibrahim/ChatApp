package com.example.chatapp.feature.auth.signin

import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.chatapp.data.repo.FireStoreRepositoryImp
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SignInViewModel @Inject constructor(
   // private val auth: FirebaseAuth
): ViewModel() {

    val repo= FireStoreRepositoryImp()

   private var _state by mutableStateOf<SignInState>(SignInState.Nothing)
    val state: State<SignInState> = derivedStateOf { _state }


    fun signIn(email: String,password:String){
        _state = SignInState.Loading
        FirebaseAuth.getInstance().signInWithEmailAndPassword(email,password)
            .addOnCompleteListener {task->
                if(task.isSuccessful){
                    val ui = FirebaseAuth.getInstance().currentUser?.uid
                     task.result.user?.let {
                         repo.setPlayerId(ui)
                         _state= SignInState.Success
                         return@addOnCompleteListener
                     }
                   _state= SignInState.Error
                }else{
                    _state= SignInState.Error
                }
            }


    }
}
sealed class SignInState{
    object Nothing:SignInState()
    object Loading:SignInState()
    object Success:SignInState()
    object Error:SignInState()
}