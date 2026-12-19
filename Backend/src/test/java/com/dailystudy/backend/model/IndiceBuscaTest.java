package com.dailystudy.backend.model;

import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.index.CompoundIndex;

import java.util.Arrays;

import static com.mongodb.assertions.Assertions.assertTrue;

class IndiceBuscaTest {

    @Test
    void indiceUnicoDeveIncluirCampo() {
        CompoundIndex indice = Arrays.stream(IndiceBusca.class.getAnnotationsByType(CompoundIndex.class))
                .filter(i -> i.name().equals("uk_termo_ref_campo"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("índice uk_termo_ref_campo não encontrado"));

        assertTrue(indice.unique(), "o índice precisa ser único");
        assertTrue(indice.def().contains("'campo'"),
                "o mesmo termo em campos diferentes (ex: cargo e bio) não pode ser duplicata: " + indice.def());
    }
}
