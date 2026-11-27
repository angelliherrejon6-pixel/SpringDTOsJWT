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
import com.example.demo.dto.ComentarioRequest;
import com.example.demo.dto.ComentarioResponse;

import com.example.demo.model.Comment;
import com.example.demo.model.Producto;
import com.example.demo.repo.comentarioRepo;
import com.example.demo.repo.productoRepo;

@RestController
@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
@Tag(name = "Comentarios", description = "Consultar y administrar comentarios")
@SecurityRequirement(name = "bearerAuth")
public class ComentarioController {

@Autowired
comentarioRepo repo;
@Autowired
productoRepo repoProducto;
@GetMapping("comentarios")
@PreAuthorize("permitAll()")
@SecurityRequirements
@Operation(summary = "Listar comentarios")
  public ResponseEntity<List<ComentarioResponse>> findAllcomentarios() {
    return ResponseEntity.ok(this.repo.findAll().stream().map(ComentarioResponse::from).toList());
  }

@PostMapping("comentario")
@Operation(summary = "Crear comentario")
  public ResponseEntity<ComentarioResponse> addcomentario(@Valid @RequestBody ComentarioRequest request) {
    Comment saved = repo.save(request.toEntity());
    return ResponseEntity.created(URI.create("/comentario/" + saved.getId())).body(ComentarioResponse.from(saved));
  }
  @PostMapping("comentario/{productId}")
  @Operation(summary = "Crear comentario para un producto")
  public ResponseEntity<ComentarioResponse> addcomentario(@Valid @RequestBody ComentarioRequest request,@PathVariable String productId) {
    Optional<Producto> p = repoProducto.findById(productId);
    if(p.isEmpty()){
      return ResponseEntity.notFound().build();
    }
    Comment comentario = request.toEntity();
    comentario.setProducto(p.get());
    Comment saved = repo.save(comentario);
    return ResponseEntity.created(URI.create("/comentario/" + saved.getId())).body(ComentarioResponse.from(saved));
  }
  @GetMapping("comentarios/{productId}")
  @PreAuthorize("permitAll()")
  @SecurityRequirements
  @Operation(summary = "Listar comentarios de un producto")
  public ResponseEntity<List<ComentarioResponse>>  getCommentsByProduct(@PathVariable String productId) {
    return repoProducto.findById(productId)
        .map(p -> ResponseEntity.ok(p.getComentarios().stream().map(ComentarioResponse::from).toList()))
        .orElseGet(() -> ResponseEntity.notFound().build());
  }

@GetMapping("comentario/{id}")
@PreAuthorize("permitAll()")
@SecurityRequirements
@Operation(summary = "Buscar comentario por ID")
public ResponseEntity<ComentarioResponse> getById(@PathVariable String id) {
    return repo.findById(id)
        .map(value -> ResponseEntity.ok(ComentarioResponse.from(value)))
        .orElseGet(() -> ResponseEntity.notFound().build());
}


@PutMapping("comentario/{id}")
@Operation(summary = "Reemplazar comentario")
public ResponseEntity<ComentarioResponse> putusuari(@PathVariable String id, @Valid @RequestBody ComentarioRequest request) {
    return repo.findById(id)
        .map(comentario -> {
            request.updateEntity(comentario);
            return ResponseEntity.ok(ComentarioResponse.from(repo.save(comentario)));
        })
        .orElseGet(() -> ResponseEntity.notFound().build());
}

@DeleteMapping("comentario/{id}")
@Operation(summary = "Eliminar comentario")
public ResponseEntity<Void> deleteMailbox(@PathVariable String id) {
    if (!repo.existsById(id)) {
        return ResponseEntity.notFound().build();
    }
    repo.deleteById(id);
    return ResponseEntity.noContent().build();
}
}

