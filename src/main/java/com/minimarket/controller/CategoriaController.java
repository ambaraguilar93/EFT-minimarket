package com.minimarket.controller;

import com.minimarket.entity.Categoria;
import com.minimarket.service.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/categorias")
@Tag(name = "Categorías", description = "Gestión de las categorías del catálogo de productos del Minimarket")
public class CategoriaController {

        @Autowired
        private CategoriaService categoriaService;

        private static final String EJEMPLO_CATEGORIA = "{\n"
                        + "  \"nombre\": \"Bebidas\"\n"
                        + "}";

        @Operation(summary = "Listar todas las categorías", description = "Retorna la lista completa de categorías del catálogo")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Lista de categorías obtenida exitosamente"),
                        @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
                        @ApiResponse(responseCode = "403", description = "No tiene permisos para acceder a este recurso")
        })
        @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO','CLIENTE')")
        @GetMapping(produces = MediaTypes.HAL_JSON_VALUE)
        public CollectionModel<EntityModel<Categoria>> listarCategorias() {
                List<EntityModel<Categoria>> categorias = categoriaService.findAll().stream()
                                .map(categoria -> EntityModel.of(categoria,
                                                linkTo(methodOn(CategoriaController.class)
                                                                .obtenerCategoriaPorId(categoria.getId()))
                                                                .withSelfRel(),
                                                linkTo(methodOn(CategoriaController.class).listarCategorias())
                                                                .withRel("lista-categorias")))
                                .collect(Collectors.toList());

                return CollectionModel.of(categorias,
                                linkTo(methodOn(CategoriaController.class).listarCategorias()).withSelfRel());
        }

        @Operation(summary = "Obtener categoría por ID", description = "Retorna una categoría específica según su identificador")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Categoría encontrada"),
                        @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
                        @ApiResponse(responseCode = "403", description = "No tiene permisos para acceder a este recurso"),
                        @ApiResponse(responseCode = "404", description = "Categoría no encontrada")
        })
        @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO','CLIENTE')")
        @GetMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
        public ResponseEntity<EntityModel<Categoria>> obtenerCategoriaPorId(@PathVariable Long id) {
                Categoria categoria = categoriaService.findById(id);
                if (categoria == null) {
                        return ResponseEntity.notFound().build();
                }
                EntityModel<Categoria> model = EntityModel.of(categoria,
                                linkTo(methodOn(CategoriaController.class).obtenerCategoriaPorId(id)).withSelfRel(),
                                linkTo(methodOn(CategoriaController.class).listarCategorias())
                                                .withRel("lista-categorias"));
                return ResponseEntity.ok(model);
        }

        @Operation(summary = "Crear una nueva categoría", description = "Registra una nueva categoría en el catálogo del Minimarket")
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Categoría creada exitosamente"),
                        @ApiResponse(responseCode = "400", description = "Datos de la categoría inválidos"),
                        @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
                        @ApiResponse(responseCode = "403", description = "No tiene permisos para crear categorías")
        })
        @PreAuthorize("hasRole('ADMINISTRADOR')")
        @PostMapping(produces = MediaTypes.HAL_JSON_VALUE)
        public ResponseEntity<EntityModel<Categoria>> guardarCategoria(
                        @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(schema = @Schema(implementation = Categoria.class), examples = @ExampleObject(value = EJEMPLO_CATEGORIA))) @RequestBody Categoria categoria) {
                Categoria guardada = categoriaService.save(categoria);
                EntityModel<Categoria> model = EntityModel.of(guardada,
                                linkTo(methodOn(CategoriaController.class).obtenerCategoriaPorId(guardada.getId()))
                                                .withSelfRel(),
                                linkTo(methodOn(CategoriaController.class).listarCategorias())
                                                .withRel("lista-categorias"));
                return ResponseEntity.status(HttpStatus.CREATED).body(model);
        }

        @Operation(summary = "Actualizar una categoría", description = "Actualiza los datos de una categoría existente")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Categoría actualizada exitosamente"),
                        @ApiResponse(responseCode = "400", description = "Datos de la categoría inválidos"),
                        @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
                        @ApiResponse(responseCode = "403", description = "No tiene permisos para actualizar categorías"),
                        @ApiResponse(responseCode = "404", description = "Categoría no encontrada")
        })
        @PreAuthorize("hasRole('ADMINISTRADOR')")
        @PutMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
        public ResponseEntity<EntityModel<Categoria>> actualizarCategoria(
                        @PathVariable Long id,
                        @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(schema = @Schema(implementation = Categoria.class), examples = @ExampleObject(value = EJEMPLO_CATEGORIA))) @RequestBody Categoria categoria) {
                Categoria existente = categoriaService.findById(id);
                if (existente == null) {
                        return ResponseEntity.notFound().build();
                }
                categoria.setId(id);
                Categoria actualizada = categoriaService.save(categoria);
                EntityModel<Categoria> model = EntityModel.of(actualizada,
                                linkTo(methodOn(CategoriaController.class).obtenerCategoriaPorId(id)).withSelfRel(),
                                linkTo(methodOn(CategoriaController.class).listarCategorias())
                                                .withRel("lista-categorias"));
                return ResponseEntity.ok(model);
        }

        @Operation(summary = "Eliminar una categoría", description = "Elimina una categoría del catálogo según su ID")
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "Categoría eliminada exitosamente"),
                        @ApiResponse(responseCode = "401", description = "No autenticado: falta o es inválido el token JWT"),
                        @ApiResponse(responseCode = "403", description = "No tiene permisos para eliminar categorías"),
                        @ApiResponse(responseCode = "404", description = "Categoría no encontrada")
        })
        @PreAuthorize("hasRole('ADMINISTRADOR')")
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> eliminarCategoria(@PathVariable Long id) {
                Categoria categoria = categoriaService.findById(id);
                if (categoria == null) {
                        return ResponseEntity.notFound().build();
                }
                categoriaService.deleteById(id);
                return ResponseEntity.noContent().build();
        }
}