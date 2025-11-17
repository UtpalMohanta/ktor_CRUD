package com.example

import io.ktor.serialization.gson.*
import kotlinx.serialization.Serializable
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.request.*
import com.example.User


@Serializable
data class User(
    val id: Int,
    val name:String,
    val email:String
)

val users=mutableListOf<User>()

fun Application.configureRouting() {
    routing {
        
        route("/users"){

            get("/"){
                call.respond(users)
            }

            get("/{id}"){
                val id=call.parameters["id"]?.toIntOrNull()
                val user=users.find {it.id==id}

                if(user!=null){
                    call.respond(user)
                }else{
                    call.respondText("User not found", status=io.ktor.http.HttpStatusCode.NotFound)
                }

            }
            post("/"){
                val user=call.receive<User>()
                users.add(user)
                call.respondText("User added: ${user.name}")

            }

            put("/{id}"){
                val id=call.parameters["id"]?.toIntOrNull()
                val newUser=call.receive<User>()
                val index=users.indexOfFirst{it.id==id}

                if(index!=-1){
                    users[index]=newUser
                    call.respondText("User updated: ${newUser.name}")
                }else{
                   call.respondText("User not found", status = io.ktor.http.HttpStatusCode.NotFound)
                }
            }
            delete("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                val removed = users.removeIf { it.id == id }

                if (removed) {
                    call.respondText("User deleted.")
                } else {
                    call.respondText("User not found", status = io.ktor.http.HttpStatusCode.NotFound)
                }
            }
        }
    }
}
