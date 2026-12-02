package com.example.demo.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.model.EstadoPedido;
import com.example.demo.model.Usuario;
import com.example.demo.services.PedidoService;
import com.example.demo.services.ProductoService;
import com.example.demo.services.UsuarioService;

import jakarta.validation.Valid;

@Controller
public class AccesoController {

    private final UsuarioService usuarioService;
    private final PedidoService pedidoService;
    private final ProductoService productoService;

    public AccesoController(UsuarioService usuarioService, PedidoService pedidoService,
            ProductoService productoService) {
        this.usuarioService = usuarioService;
        this.pedidoService = pedidoService;
        this.productoService = productoService;
    }

    @GetMapping("/")
    public String inicio() {
        return "redirect:/menu";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/registro")
    public String mostrarRegistro(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute("usuario") Usuario usuario, BindingResult result,
            @RequestParam String confirmar) {

        if (!result.hasFieldErrors("username") && usuarioService.usernameEnUso(usuario.getUsername(), null)) {
            result.rejectValue("username", "duplicado", "Ese nombre de usuario ya está registrado");
        }
        if (!result.hasFieldErrors("email") && usuarioService.emailEnUso(usuario.getEmail(), null)) {
            result.rejectValue("email", "duplicado", "Ese correo electrónico ya está registrado");
        }
        if (usuario.getPassword() == null || usuario.getPassword().length() < 6) {
            result.rejectValue("password", "corta", "La contraseña debe tener al menos 6 caracteres");
        } else if (!usuario.getPassword().equals(confirmar)) {
            result.rejectValue("password", "diferente", "Las contraseñas no coinciden");
        }
        if (result.hasErrors()) {
            return "registro";
        }

        usuarioService.registrar(usuario);
        return "redirect:/login?registrado";
    }

    @GetMapping("/menu")
    public String menu(Principal principal, Model model) {
        Usuario usuario = usuarioService.buscarPorUsername(principal.getName());

        if (usuario.isCliente()) {
            model.addAttribute("totalPedidos", pedidoService.contarDeCliente(usuario.getUsername()));
        } else {
            model.addAttribute("pendientes", pedidoService.contar(EstadoPedido.PENDIENTE));
            model.addAttribute("enPreparacion", pedidoService.contar(EstadoPedido.EN_PREPARACION));
            model.addAttribute("listos", pedidoService.contar(EstadoPedido.LISTO));
            model.addAttribute("stockBajo", productoService.listarStockBajo());
        }
        return "menu";
    }

    @GetMapping("/acceso-denegado")
    public String accesoDenegado() {
        return "acceso-denegado";
    }
}
