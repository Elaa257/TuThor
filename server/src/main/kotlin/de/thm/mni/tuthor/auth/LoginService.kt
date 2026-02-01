package de.thm.mni.tuthor.auth

import de.thm.mni.tuthor.helpers.HashingUtils
import de.thm.mni.tuthor.user.basic.IUserRepo
import de.thm.mni.tuthor.user.basic.UserRepo
import de.thm.mni.tuthor.user.basic.models.UserCreateDTO
import de.thm.mni.tuthor.user.basic.toResponseDTO
import java.security.interfaces.RSAPrivateKey

class LoginService(val userRepo : IUserRepo) {
    fun login(loginDTO : LoginDTO, privateKey: RSAPrivateKey) : LoginResponseDTO? {
        val user = userRepo.getByEmailLogin(loginDTO.email) ?: return null
        if (!HashingUtils.comparePW(loginDTO.password, user.passwordHash) ) {print("wrong password"); return null}
        val token = createJWT(user.id, user.role, privateKey)
        return LoginResponseDTO(
            token = token
        )
    }
    fun register(createDTO : UserCreateDTO, privateKey : RSAPrivateKey) : UserRegisterDTO{
       val user = userRepo.create(createDTO)
        val token = createJWT(user.id, user.role, privateKey)
        return UserRegisterDTO(
            user.toResponseDTO(),
            token
        )
    }
}