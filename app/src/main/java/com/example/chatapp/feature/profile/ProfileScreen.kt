package com.example.chatapp.feature.profile

import android.Manifest
import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.chatapp.R
import com.example.chatapp.feature.home.ChatViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavHostController){
    val viewModel: ChatViewModel= hiltViewModel()
    val context= LocalContext.current
    val currentUser = viewModel.currentUser.value
    var name by rememberSaveable { mutableStateOf( "") }
    var bitmap by remember  { mutableStateOf<Bitmap?>( null) }
    var tempCamImg by remember  { mutableStateOf<Bitmap?>( null) }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    var showImagePickerSheet by rememberSaveable { mutableStateOf(false) }

    val galleyLauncher= rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ){uri->
        uri?.let {
            if (Build.VERSION.SDK_INT < 28) {
                bitmap = MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
            } else {
                val source = uri?.let {
                    ImageDecoder.createSource(context.contentResolver, it)
                }
                bitmap = source?.let {
                    ImageDecoder.decodeBitmap(it)
                }!!
            }
            showImagePickerSheet=false
        }

    }
    val cameraLauncher=rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { Bitmab->
        Bitmab?.let {
            //bitmap=it
            tempCamImg=it
           // Toast.makeText(context, "done$bitmap", Toast.LENGTH_SHORT).show()
            showImagePickerSheet=false
        }
       // Toast.makeText(context, "$bitmap", Toast.LENGTH_SHORT).show()

    }
    val camPermission=rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {isGranted->
        if(isGranted){
            cameraLauncher.launch()

        }else{
            Toast.makeText(context, "Permission Denied", Toast.LENGTH_SHORT).show()
        }

    }
    val photoPermission=rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {isGranted->
        if(isGranted){
            galleyLauncher.launch("image/*")

        }else{
            Toast.makeText(context, "Permission Denied", Toast.LENGTH_SHORT).show()
        }

    }


    LaunchedEffect(currentUser) {
        if(tempCamImg==null) {
            viewModel.loadCurrentUser()
            name = currentUser?.name ?: ""
            bitmap =
                currentUser?.imageBase64?.let { viewModel.base64ToBitmap(it) }
        }else{
            bitmap=tempCamImg

        }

    }




    Column(
        modifier = Modifier.fillMaxSize(),
    ) {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.secondary
            ),
            modifier = Modifier.fillMaxWidth(),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                           navController.popBackStack()
                        }
                    ) {
                        Icon(
                            Icons.Default.ArrowBack, contentDescription = "back",
                            modifier = Modifier.size(30.dp),
                            tint= MaterialTheme.colorScheme.background
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))


                        Text(
                            text ="My Profile",
                           // fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color=MaterialTheme.colorScheme.background.copy(alpha = 0.7f)
                        )

                }

            }
        )
        Spacer(modifier = Modifier.size(30.dp))

        if(currentUser!=null) {

            Column(
                modifier = Modifier,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                bitmap=tempCamImg?:bitmap

                Image(
                    bitmap =  bitmap?.asImageBitmap()
                        ?: ImageBitmap.imageResource(R.drawable.default_profile),
                    contentDescription = "profile picture",
                    modifier = Modifier
                        .size(150.dp)
                        .clip(CircleShape)
                        .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                        .clickable {
                            showImagePickerSheet = true

                        },
                    contentScale = ContentScale.Crop
                )

                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                    },
                    label = {
                        Text(text = "Name")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
                Button(
                    onClick = {

                        if(name.isNotBlank()) {
                            viewModel.updateCurrentUser(name, bitmap)
                            tempCamImg = null
                            Toast.makeText(context, "Changes Saved Successfully", Toast.LENGTH_SHORT)
                                .show()
                        }
                        else{
                            Toast.makeText(context, "Name is empty", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Save Changes")
                }
            }

            if (showImagePickerSheet) {
                TakePicture(
                    onDismiss = {
                        showImagePickerSheet = false
                    },
                    onCameraClick = {
                        camPermission.launch(Manifest.permission.CAMERA)
                    },
                    onGalleryClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            photoPermission.launch(Manifest.permission.READ_MEDIA_IMAGES)
                        } else {
                            photoPermission.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
                        }
                    }
                )
            }
        }else{
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ){
                CircularProgressIndicator()
            }
        }


    }
}

@SuppressLint("CoroutineCreationDuringComposition")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TakePicture(  onDismiss: () -> Unit, onCameraClick: () -> Unit,onGalleryClick: () -> Unit) {
    val bottomSheetState  = rememberModalBottomSheetState()

    ModalBottomSheet(
        onDismissRequest = {onDismiss()},
        sheetState = bottomSheetState,
        content = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .background(MaterialTheme.colorScheme.secondary.copy(0.08f))
            ){

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text(
                        text="Add Photo!",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(15.dp),
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.SansSerif
                    )

                    Divider(
                        modifier = Modifier
                            .height(1.dp)
                            .padding(bottom = 5.dp)
                            .background(Color.LightGray)
                    )
                    Text(
                        text="Open Camera",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(15.dp)
                            .clickable {
                                onCameraClick()
                                onDismiss()
                            }
                    )
                    Divider(
                        modifier = Modifier
                            .height(0.5.dp)
                            .padding(5.dp)
                            .background(Color.LightGray)
                    )
                    Text(
                        text="Open Galley",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(15.dp)
                            .clickable {
                                onGalleryClick()
                                onDismiss()
                            }
                    )
                    Divider(
                        modifier = Modifier
                            .height(0.5.dp)
                            .padding(5.dp)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Text(
                        text="Cancel",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(15.dp)
                            .clickable {
                                onDismiss()
                            }
                    )


                }
            }
        },
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        modifier = Modifier.background(MaterialTheme.colorScheme.background)
    )

}





