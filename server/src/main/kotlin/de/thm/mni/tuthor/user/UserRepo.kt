package de.thm.mni.tuthor.User
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.helpers.Repository
import de.thm.mni.tuthor.user.User
import de.thm.mni.tuthor.user.UserCreateDTO
import de.thm.mni.tuthor.user.UserUpdateDTO
import de.thm.mni.tuthor.user.Users
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.like
import org.jetbrains.exposed.v1.core.lowerCase
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

class UserRepo : Repository<User>{
    override val entityClass = User
    override val entityName: String = "User"

    fun create(dto : UserCreateDTO): User {
        return transaction { User.new {
            name = dto.name
            university = dto.university
            email = dto.email
            passwordHash = dto.password
        } }

    }

    fun findByName(name : String) : List<User>{
        return transaction { User.find { Users.name.lowerCase() like "%$name%".lowercase() }
            .orderBy(Users.id to SortOrder.ASC)
            .toList() }
    }

    fun update(dto: UserUpdateDTO): User {


        return transaction{ User.findByIdAndUpdate(dto.id) {
            it.name = dto.name ?: it.name
            it.university= dto.university ?: it.university
        } ?: throw IdNotFoundException(dto.id, entityName)
        }
    }
}