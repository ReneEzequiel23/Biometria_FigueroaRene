package figueroa.rene.biometricauth.data

val USER = "rene.figueroa@correo.com"
val PASSWORD = "12345678"

fun authenticate(user: String, password:String): Boolean{
    if (user.equals(USER, true) && password.equals(PASSWORD,true)){
        return true
    }
        return false
}