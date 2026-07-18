package com.minimarket.controller;

import com.minimarket.entity.Usuario;
import com.minimarket.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios", description = "Administración de clientes y roles del Minimarket")
public class UsuarioController {

        @Autowired
        private UsuarioService usuarioService;

        private static final String EJEMPLO_USUARIO = "{\n"
                        + "  \"username\": \"jperez\",\n"
                        + "  \"password\": \"claveSegura123\",\n"
                        + "  \"roles\": [ { \"id\": 2 } ]\n"
                        + "}";

        @Operation(summary = "Listar todos los usuarios", description = "Retorna la lista de todos los usuarios registrados en el sistema")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Lista de usuarios obtenida exitosamente"),
                        @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
                        @ApiResponse(responseCode = "403", description = "No tiene permisos para acceder a este recurso")
        })
        @PreAuthorize("hasRole('ADMINISTRADOR')")
        @GetMapping(produces = MediaTypes.HAL_JSON_VALUE)
        public CollectionModel<EntityModel<Usuario>> listarUsuarios() {
                List<EntityModel<Usuario>> usuarios = usuarioService.findAll().stream()
                                .map(usuario -> EntityModel.of(usuario,
                                                linkTo(methodOn(UsuarioController.class)
                                                                .obtenerUsuarioPorId(usuario.getId())).withSelfRel(),
                                                linkTo(methodOn(UsuarioController.class).listarUsuarios())
                                                                .withRel("lista-usuarios")))
                                .collect(Collectors.toList());

                return CollectionModel.of(usuarios,
                                linkTo(methodOn(UsuarioController.class).listarUsuarios()).withSelfRel());
        }

        @Operation(summary = "Obtener usuario por ID", description = "Retorna los datos de un usuario específico según su identificador")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
                        @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
                        @ApiResponse(responseCode = "403", description = "No tiene permisos para acceder a este recurso"),
                        @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
        })
        @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
        @GetMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
        public ResponseEntity<EntityModel<Usuario>> obtenerUsuarioPorId(@PathVariable Long id) {
                Optional<Usuario> usuario = usuarioService.findById(id);
                if (usuario.isEmpty()) {
                        return ResponseEntity.notFound().build();
                }
                EntityModel<Usuario> model = EntityModel.of(usuario.get(),
                                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(id)).withSelfRel(),
                                linkTo(methodOn(UsuarioController.class).listarUsuarios()).withRel("lista-usuarios"),
                                linkTo(methodOn(CarritoController.class).listarCarrito()).withRel("carrito"));
                return ResponseEntity.ok(model);
        }

        @Operation(summary = "Agregar un nuevo usuario", description = "Registra un nuevo usuario en el sistema con sus roles asignados")
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Usuario creado exitosamente"),
                        @ApiResponse(responseCode = "400", description = "Datos del usuario inválidos (validación fallida)"),
                        @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
                        @ApiResponse(responseCode = "403", description = "No tiene permisos para crear usuarios")
        })
        @PreAuthorize("hasRole('ADMINISTRADOR')")
        @PostMapping(produces = MediaTypes.HAL_JSON_VALUE)
        public ResponseEntity<EntityModel<Usuario>> guardarUsuario(
                        @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(schema = @Schema(implementation = Usuario.class), examples = @ExampleObject(value = EJEMPLO_USUARIO))) @Valid @RequestBody Usuario usuario) {
                Usuario guardado = usuarioService.save(usuario);
                EntityModel<Usuario> model = EntityModel.of(guardado,
                                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(guardado.getId()))
                                                .withSelfRel(),
                                linkTo(methodOn(UsuarioController.class).listarUsuarios()).withRel("lista-usuarios"));
                return ResponseEntity.status(HttpStatus.CREATED).body(model);
        }

        @Operation(summary = "Actualizar un usuario", description = "Actualiza los datos de un usuario existente")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Usuario actualizado exitosamente"),
                        @ApiResponse(responseCode = "400", description = "Datos del usuario inválidos (validación fallida)"),
                        @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
                        @ApiResponse(responseCode = "403", description = "No tiene permisos para actualizar usuarios"),
                        @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
        })
        @PreAuthorize("hasRole('ADMINISTRADOR')")
        @PutMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
        public ResponseEntity<EntityModel<Usuario>> actualizarUsuario(
                        @PathVariable Long id,
                        @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(schema = @Schema(implementation = Usuario.class), examples = @ExampleObject(value = EJEMPLO_USUARIO))) @Valid @RequestBody Usuario usuario) {
                Optional<Usuario> existente = usuarioService.findById(id);
                if (existente.isEmpty()) {
                        return ResponseEntity.notFound().build();
                }
                usuario.setId(id);
                Usuario actualizado = usuarioService.save(usuario);
                EntityModel<Usuario> model = EntityModel.of(actualizado,
                                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(id)).withSelfRel(),
                                linkTo(methodOn(UsuarioController.class).listarUsuarios()).withRel("lista-usuarios"));
                return ResponseEntity.ok(model);
        }

        @Operation(summary = "Eliminar un usuario", description = "Elimina un usuario del sistema según su ID")
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "Usuario eliminado exitosamente"),
                        @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
                        @ApiResponse(responseCode = "403", description = "No tiene permisos para eliminar usuarios"),
                        @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
        })
        @PreAuthorize("hasRole('ADMINISTRADOR')")
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> eliminarUsuario(@PathVariable Long id) {
                Optional<Usuario> usuario = usuarioService.findById(id);
                if (usuario.isEmpty()) {
                        return ResponseEntity.notFound().build();
                }
                usuarioService.deleteById(id);
                return ResponseEntity.noContent().build();
        }
}