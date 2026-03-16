package com.gft.desafio_api.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.gft.desafio_api.models.Envio;

@Repository
public interface EnvioRepository extends JpaRepository<Envio, Long>{

}
