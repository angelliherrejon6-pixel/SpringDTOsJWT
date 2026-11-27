package com.example.demo.controllers;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import com.example.demo.dto.CategoriaRequest;
import com.example.demo.dto.CategoriaResponse;

import com.example.demo.model.Department;
import com.example.demo.model.Producto;
import com.example.demo.repo.categoriaRepo;
import com.example.demo.repo.productoRepo;

@RestController
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Categorias", description = "Consultar y administrar categorias")
@SecurityRequirement(name = "bearerAuth")
public class CategoriaController {

@Autowired
categoriaRepo repo;
@Autowired
productoRepo repoProducto;
@GetMapping("categorias")
@PreAuthorize("permitAll()")
@SecurityRequirements
@Operation(summary = "Listar categorias")
  public ResponseEntity<List<CategoriaResponse>> findAllcategoria() {
    return ResponseEntity.ok(this.repo.findAll().stream().map(CategoriaResponse::from).toList());
  }

@PostMapping("categoria")
@Operation(summary = "Crear categoria")
  public ResponseEntity<CategoriaResponse> addcategoria(@Valid @RequestBody CategoriaRequest request) {
    Department saved = repo.save(request.toEntity());
    return ResponseEntity.created(URI.create("/categoria/" + saved.getId())).body(CategoriaResponse.from(saved));
  }
  @PostMapping("addProductoCategoria/{productId}/{categoriaId}")
  @Operation(summary = "Asociar un producto con una categoria")
  public ResponseEntity<CategoriaResponse> addcategoria(@PathVariable String productId ,@PathVariable String categoriaId) {
    Optional<Producto> p = repoProducto.findById(productId);
    Optional<Department> d = repo.findById(categoriaId);
    if(d.isEmpty() || p.isEmpty()){
        return ResponseEntity.notFound().build();
    }
    d.get().getProductos().add(p.get());
    return ResponseEntity.ok(CategoriaResponse.from(repo.save(d.get())));

  }
  @GetMapping("categoria/producto/{productId}")
  @PreAuthorize("permitAll()")
  @SecurityRequirements
  @Operation(summary = "Listar categorias de un producto")
  public ResponseEntity<List<CategoriaResponse>>  getDepartmentsByProduct(@PathVariable String productId) {
    return repoProducto.findById(productId)
        .map(p -> ResponseEntity.ok(p.getDeparments().stream().map(CategoriaResponse::from).toList()))
        .orElseGet(() -> ResponseEntity.notFound().build());
  }

@GetMapping("categoria/{id}")
@PreAuthorize("permitAll()")
@SecurityRequirements
@Operation(summary = "Buscar categoria por ID")
public ResponseEntity<CategoriaResponse> getById(@PathVariable String id) {
    return repo.findById(id)
        .map(value -> ResponseEntity.ok(CategoriaResponse.from(value)))
        .orElseGet(() -> ResponseEntity.notFound().build());
}


@PutMapping("categoria/{id}")
@Operation(summary = "Reemplazar categoria")
public ResponseEntity<CategoriaResponse> putDepartment(@PathVariable String id, @Valid @RequestBody CategoriaRequest request) {
    return repo.findById(id)
        .map(categoria -> {
            request.updateEntity(categoria);
            return ResponseEntity.ok(CategoriaResponse.from(repo.save(categoria)));
        })
        .orElseGet(() -> ResponseEntity.notFound().build());
}

@DeleteMapping("categoria/{id}")
@Operation(summary = "Eliminar categoria")
public ResponseEntity<Void> deleteDeparment(@PathVariable String id) {
    if (!repo.existsById(id)) {
        return ResponseEntity.notFound().build();
    }
    repo.deleteById(id);
    return ResponseEntity.noContent().build();
}
}