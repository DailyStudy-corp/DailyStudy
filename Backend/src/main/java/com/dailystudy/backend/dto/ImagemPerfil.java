package com.dailystudy.backend.dto;

import com.dailystudy.backend.validation.ImagemSegura;

public record ImagemPerfil(@ImagemSegura String img_perfil,@ImagemSegura String banner_perfil) {

}
