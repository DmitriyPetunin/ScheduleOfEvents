package ru.kpfu.itis.tomatoevents.controller

import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.ui.set
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import ru.kpfu.itis.tomatoevents.entity.User
import ru.kpfu.itis.tomatoevents.service.UserDetailsServiceImpl
import ru.kpfu.itis.tomatoevents.service.VipClientApplicationService

@Controller
@RequestMapping("/vip-client")
class VipClientController(
    private val userDetailsServiceImpl: UserDetailsServiceImpl,
    private val vipClientApplicationService: VipClientApplicationService
) {

    @GetMapping("/register")
    fun submitForm(model:Model):String{
        val auth = SecurityContextHolder.getContext().authentication
        val userDetails = auth.principal as UserDetails

        val name = userDetails.username

        val user = userDetailsServiceImpl.findByUserName(name)
        model["user"] = user
        val app = user?.let {
            vipClientApplicationService.findByOwnerId(it.id)
        }

        return if (app != null){
             "client/success"
        } else "client/register"

    }

    @PostMapping("/send")
    fun register(user:User){

    }
}