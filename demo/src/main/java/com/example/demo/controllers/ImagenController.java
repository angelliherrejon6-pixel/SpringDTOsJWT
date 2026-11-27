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
import com.example.demo.dto.ImagenRequest;
import com.example.demo.dto.ImagenResponse;


import com.example.demo.model.Producto;
import com.example.demo.model.Image;
import com.example.demo.repo.imagenRepo;
import com.example.demo.repo.productoRepo;

@RestController
@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
@Tag(name = "Imagenes", description = "Consultar y administrar imagenes")
@SecurityRequirement(name = "bearerAuth")
public class ImagenController {

@Autowired
imagenRepo repo;
@Autowired
productoRepo repoProducto;
@GetMapping("imagenes")
@PreAuthorize("permitAll()")
@SecurityRequirements
@Operation(summary = "Listar imagenes")
  public ResponseEntity<List<ImagenResponse>> findAllimagenes() {
    return ResponseEntity.ok(this.repo.findAll().stream().map(ImagenResponse::from).toList());
  }

@PostMapping("imagen")
@Operation(summary = "Crear imagen")
  public ResponseEntity<ImagenResponse> addimagen(@Valid @RequestBody ImagenRequest request) {
    Image saved = repo.save(request.toEntity());
    return ResponseEntity.created(URI.create("/imagen/" + saved.getId())).body(ImagenResponse.from(saved));
  }
  @PostMapping("imagen/{productId}")
  @Operation(summary = "Crear imagen para un producto")
  public ResponseEntity<ImagenResponse> addimagen(@Valid @RequestBody ImagenRequest request,@PathVariable String productId) {
    Optional<Producto> p = repoProducto.findById(productId);
    if(p.isEmpty()){
      return ResponseEntity.notFound().build();
    }
    Image imagen = request.toEntity();
    imagen.setProducto(p.get());
    Image saved = repo.save(imagen);
    return ResponseEntity.created(URI.create("/imagen/" + saved.getId())).body(ImagenResponse.from(saved));
  }
  @GetMapping("imagenes/producto/{productId}")
  @PreAuthorize("permitAll()")
  @SecurityRequirements
  @Operation(summary = "Listar imagenes de un producto")
  public ResponseEntity<List<ImagenResponse>>  getImagensByProduct(@PathVariable String productId) {
    return repoProducto.findById(productId)
        .map(p -> ResponseEntity.ok(p.getImagenes().stream().map(ImagenResponse::from).toList()))
        .orElseGet(() -> ResponseEntity.notFound().build());
  }

@GetMapping("imagen/{id}")
@PreAuthorize("permitAll()")
@SecurityRequirements
@Operation(summary = "Buscar imagen por ID")
public ResponseEntity<ImagenResponse> getById(@PathVariable String id) {
    return repo.findById(id)
        .map(value -> ResponseEntity.ok(ImagenResponse.from(value)))
        .orElseGet(() -> ResponseEntity.notFound().build());
}


@PutMapping("imagen/{id}")
@Operation(summary = "Reemplazar imagen")
public ResponseEntity<ImagenResponse> putusuari(@PathVariable String id, @Valid @RequestBody ImagenRequest request) {
    return repo.findById(id)
        .map(imagen -> {
            request.updateEntity(imagen);
            return ResponseEntity.ok(ImagenResponse.from(repo.save(imagen)));
        })
        .orElseGet(() -> ResponseEntity.notFound().build());
}

@DeleteMapping("imagen/{id}")
@Operation(summary = "Eliminar imagen")
public ResponseEntity<Void> deleteMailbox(@PathVariable String id) {
    if (!repo.existsById(id)) {
        return ResponseEntity.notFound().build();
    }
    repo.deleteById(id);
    return ResponseEntity.noContent().build();
}
}

