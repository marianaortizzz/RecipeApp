package org.example.project.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.ktor.http.ContentType
import kotlinx.coroutines.launch
import org.example.project.data.services.KtorfitFactory
import org.example.project.data.services.Preferences
import org.example.project.models.LoginBody
import org.example.project.models.RegisterBody
import org.example.project.screens.RegisterScreen

class AuthViewModel() : ViewModel(){
    //instancia de ktorfit
    val authService = KtorfitFactory.getAuthService()
    // TODO: USAR EL MENSAJE PARA UN SNAKBAR
    var message by mutableStateOf("")
    val preferences = Preferences
    var isLogged by mutableStateOf(preferences.getIsLogged())


    fun register(name:String, email: String, password: String){
        viewModelScope.launch {
            try{
                val register = RegisterBody(
                    name = name,
                    email=email,
                    password= password
                )
                val result =authService.register(register)
                if(result.isLogged){
                    isLogged = true
                    preferences.saveIsLogged(true)
                    preferences.saveUserId(result.userId)
                    message= "El usuario se registro correctamente"
                    //TODO : CREAR LA NAVEGACIÓN
                }else{
                    message = result.message
                }
                println(result.toString())
            }catch (e: Exception){
                message = "No se pudo registrar el usuario"
                println(e.toString())
            }
        }
    }

    fun login(email: String, password:String){
        viewModelScope.launch{
            try{
                val request = LoginBody(
                    email = email,
                    password= password
                )
                val response = authService.login(request)
                if(response.isLogged){
                    isLogged = true
                    println("Bienvenido")
                    preferences.saveIsLogged(true)
                    preferences.saveUserId(response.userId)
                    // TODO: NAVEGAR A HOME Y GUARDAR EL USERID EN MEMORIA
                }
                else{
                    println("Algo no esta bien")
                    message = response.message
                }
            }catch(e: Exception){
                println(e.toString())
            }

        }
    }
    //servicio de auth
    //mandar a llamar a la api
}