package com.example.chatapp.feature.auth.signup

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.chatapp.R
import com.example.chatapp.feature.auth.signin.SignInState


@Composable
fun SignUpScreen(navController: NavHostController) {
    val viewModel: SignUpViewModel= hiltViewModel()
    val uiState by viewModel.state
    var name by rememberSaveable{ mutableStateOf("") }
    var password by rememberSaveable{ mutableStateOf("") }
    var confirmPassword by rememberSaveable{ mutableStateOf("") }
    var email by rememberSaveable{ mutableStateOf("") }
    var showPassword by rememberSaveable{ mutableStateOf(false) }
    val context= LocalContext.current


    LaunchedEffect(uiState) {
        when(uiState){
            SignUpState.Success -> {
                navController.popBackStack()
                navController.navigate("home")
                Toast.makeText(context, "Sign Up Successful", Toast.LENGTH_SHORT).show()
            }
            SignUpState.Error -> {
                Toast.makeText(context, "Sign Up Failed", Toast.LENGTH_SHORT).show()
            }
            else->{}

        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(   16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        val img=if(isSystemInDarkTheme()) R.drawable.dark_logo else R.drawable.light_logo
        Image(
            painter = painterResource(img),
            contentDescription = null,
            modifier = Modifier
                .size(200.dp)
        )


        Spacer(modifier = Modifier.padding(16.dp))

        OutlinedTextField(
            textStyle = TextStyle(color= MaterialTheme.colorScheme.onBackground),
            value = name,
            onValueChange = {
                name=it
            },
            label = {
                Text(text = stringResource(R.string.name))
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.padding(2.dp))

        OutlinedTextField(
            textStyle = TextStyle(color= MaterialTheme.colorScheme.onBackground),
            value = email,
            onValueChange = {
                email=it
            },
            label = {
                Text(text = stringResource(R.string.email) )
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.padding(2.dp))

        OutlinedTextField(
            textStyle = TextStyle(color=MaterialTheme.colorScheme.onBackground),
            value = password,
            onValueChange = {
                password = it
            },
            label = {
                Text(text = stringResource(R.string.password))
            },
            singleLine = true,
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(
                    onClick = {
                        showPassword = !showPassword
                    }
                ) {
                    Icon(
                        painter = painterResource(if (showPassword) R.drawable.visibility else R.drawable.visibility_off),
                        contentDescription = if (showPassword) "visibility" else "visibility_off"
                    )
                }
            },
            isError = password.isNotEmpty()&&confirmPassword.isNotEmpty()&&password!=confirmPassword,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.padding(2.dp))
        OutlinedTextField(
            textStyle = TextStyle(color=MaterialTheme.colorScheme.onBackground),
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
            },
            label = {
                Text(text = stringResource(R.string.confirm_password) )
            },
            singleLine = true,
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(
                    onClick = {
                        showPassword = !showPassword
                    }
                ) {
                    Icon(
                        painter = painterResource(if (showPassword) R.drawable.visibility else R.drawable.visibility_off),
                        contentDescription = if (showPassword) "visibility" else "visibility_off"
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.padding(16.dp))
        if(uiState== SignUpState.Loading){
            CircularProgressIndicator()
        }

        Button(
            onClick = {
                viewModel.signUp(name,email,password)

            },
            modifier = Modifier
                .fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                contentColor =  MaterialTheme.colorScheme.onBackground,
                containerColor = MaterialTheme.colorScheme.primary,
                disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                disabledContentColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
            ),
            enabled = name.isNotEmpty()&& email.isNotEmpty()&&password.isNotEmpty()&&password==confirmPassword&&uiState!= SignUpState.Loading

        ) {
            Text(
                text= "Sign Up",
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.padding(2.dp))
        TextButton(
            onClick = {
                 navController.popBackStack()
            }
        ) {
            Text(
                text= stringResource(R.string.already_have_an_account_sign_in)
            )
        }

    }

}

@Preview
@Composable
fun SignUpScreenPreview(){
    SignUpScreen(rememberNavController())
}