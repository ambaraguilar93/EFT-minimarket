package com.minimarket.security.config;

import com.minimarket.entity.Categoria;
import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.CategoriaRepository;
import com.minimarket.repository.RolRepository;
import com.minimarket.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

/**
 * Genera datos de prueba (roles, usuarios y categoría) para poder validar y
 * probar los endpoints documentados con OpenAPI (Swagger UI / Postman) en un
 * entorno local, sin depender de inserts manuales por H2 console.
 *
 * @Profile("dev") asegura que este seeder SOLO se ejecute cuando la app corre
 * con el perfil "dev" activo (el que se usa por defecto en desarrollo local).
 *
 * Roles del sistema: ADMINISTRADOR, EMPLEADO, CLIENTE.
 *
 * Usuarios de prueba creados:
 * - admin (rol ADMINISTRADOR) -> acceso total a la API.
 * - empleado1 (rol EMPLEADO) -> cajero/reponedor: ventas, inventario.
 * - cliente1 (rol CLIENTE) -> catálogo, carrito propio.
 */
@Configuration
@Profile("dev")
public class DataSeeder {

    @Bean
    CommandLineRunner seedDatabase(UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            CategoriaRepository categoriaRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            Rol rolAdministrador = new Rol();
            rolAdministrador.setNombre("ADMINISTRADOR");
            rolAdministrador = rolRepository.save(rolAdministrador);

            Rol rolEmpleado = new Rol();
            rolEmpleado.setNombre("EMPLEADO");
            rolEmpleado = rolRepository.save(rolEmpleado);

            Rol rolCliente = new Rol();
            rolCliente.setNombre("CLIENTE");
            rolCliente = rolRepository.save(rolCliente);

            Usuario admin = new Usuario();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("test1234"));
            admin.setRoles(Set.of(rolAdministrador));
            admin = usuarioRepository.save(admin);

            Usuario empleado1 = new Usuario();
            empleado1.setUsername("empleado1");
            empleado1.setPassword(passwordEncoder.encode("test1234"));
            empleado1.setRoles(Set.of(rolEmpleado));
            empleado1 = usuarioRepository.save(empleado1);

            Usuario cliente1 = new Usuario();
            cliente1.setUsername("cliente1");
            cliente1.setPassword(passwordEncoder.encode("test1234"));
            cliente1.setRoles(Set.of(rolCliente));
            cliente1 = usuarioRepository.save(cliente1);

            Categoria categoria = new Categoria();
            categoria.setNombre("Lácteos");
            categoria = categoriaRepository.save(categoria);

            System.out.println("=== Datos de prueba creados ===");
            System.out.println("Usuario admin/test1234 -> id=" + admin.getId() + " (rol ADMINISTRADOR)");
            System.out.println("Usuario empleado1/test1234 -> id=" + empleado1.getId() + " (rol EMPLEADO)");
            System.out.println("Usuario cliente1/test1234 -> id=" + cliente1.getId() + " (rol CLIENTE)");
            System.out.println("Categoria -> id=" + categoria.getId());
        };
    }
}