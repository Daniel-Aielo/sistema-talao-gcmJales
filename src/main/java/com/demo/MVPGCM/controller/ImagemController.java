package com.demo.MVPGCM.controller;

import com.demo.MVPGCM.modules.frota.model.Abastecimento;
import com.demo.MVPGCM.modules.frota.service.AbastecimentoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/imagens")
@RequiredArgsConstructor
public class ImagemController {

    private final AbastecimentoService abastecimentoService;

    @GetMapping("/abastecimento/{id}")
    public ResponseEntity<byte[]> getImagemAbastecimento(@PathVariable Long id) {
        return abastecimentoService.buscarPorId(id)
                .filter(Abastecimento::temFoto)
                .map(ab -> {
                    HttpHeaders headers = new HttpHeaders();

                    // Determinar o tipo de mídia
                    String contentType = ab.getFotoTipo();
                    if (contentType == null || contentType.isEmpty()) {
                        contentType = "image/jpeg";
                    }
                    headers.setContentType(MediaType.parseMediaType(contentType));

                    // Cache por 1 hora
                    headers.setCacheControl("max-age=3600");

                    return new ResponseEntity<>(ab.getFotoComprovante(), headers, HttpStatus.OK);
                })
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
}
