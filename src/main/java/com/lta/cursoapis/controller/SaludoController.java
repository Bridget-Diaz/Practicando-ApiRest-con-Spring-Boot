/*package com.lta.cursoapis.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller: Es una clase en java que gestiona las solicitudews HTTP (como GET, POST, PUT, DELEGATE)
 * que llega a la aplicacion web o API, es el puente entre el cliente y la logica de negocio o servicios.
 *
 * En otras palabras es donde se define que hacer cuando alguien visita cierta URL.
 *
 * Controlador REST: Es una clase en Java que expone rutas HTTP (URLs) para que otros sistemas puedan
 * enviarle peticiones y recibir repuestas en formato JSON
 *  - Indica que esta clase es un controlador REST
 *  - Combina @Controlador y el @ResponseBody -> retorna un algo y eso va a hacer un json
 *  - No se trabaja con vistas HTML
 * **/
//Indicamos que esta clase es un controlador Web en APIs REST
//@RestController
//Configuramos una URL para todos los metodos del controlador
//@RequestMapping("/")
/*public class SaludoController {
    @GetMapping
    public String saludar(){
        return "Hola Mundo";
    }
}*/
//@PathVariable sirve para trer datos desde la url (se utiliza en la ruta/ indicaciones/identificaciones)

//@RequestParam es una anotacion que nos permite extraer datos desde parametros, desde la consulta, oscea,
//se usa cuando el valor viene con un clave de valor en la consulta para poder filtra algo. (sirve para un parametro de consulta, para hacer un query, para hacer filtros.)
/**
 * @RequestParam http: ?clave=valor
 * **/