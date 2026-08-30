package com.example.demo;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Controller
public class DedicatoriaController {

    // Archivo donde se guardarán las respuestas en tu computadora/servidor
    private static final Path ARCHIVO_RESPUESTAS = Paths.get("respuestas.txt");

    @GetMapping("/")
    public String inicio() {
        return "index";
    }

    @PostMapping("/guardar")
    @ResponseBody
    public String guardarRespuesta(@RequestBody Map<String, String> payload) {
        String respuesta = payload.get("respuesta");

        if (respuesta != null && (respuesta.equals("Sí") || respuesta.equals("No"))) {
            try {
                // Formateamos la hora actual para saber cuándo respondió
                String fechaHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                String registro = "[" + fechaHora + "] Respuesta: " + respuesta + "\n";

                // Escribe en el archivo respuestas.txt sin borrar lo anterior
                Files.writeString(ARCHIVO_RESPUESTAS, registro, 
                        StandardOpenOption.CREATE, 
                        StandardOpenOption.APPEND);

                return "¡Gracias por tu respuesta!";
            } catch (IOException e) {
                e.printStackTrace();
                return "Error al guardar en el archivo.";
            }
        }
        return "Respuesta inválida";
    }

    // Dirección secreta para que solo tú veas qué respondió
    @GetMapping("/resultados")
    @ResponseBody
    public String verRespuestas() {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html><head><title>Resultados</title>");
        html.append("<style>body{font-family:Arial,sans-serif;padding:30px;background:#f4f4f9;}");
        html.append("h1{color:#333;} ul{background:#fff;padding:20px;border-radius:10px;box-shadow:0 2px 5px rgba(0,0,0,0.1);}");
        html.append("li{padding:8px 0;border-bottom:1px solid #eee;list-style:none;}</style></head><body>");
        html.append("<h1>📜 Historial de respuestas</h1><ul>");

        try {
            if (Files.exists(ARCHIVO_RESPUESTAS)) {
                List<String> lineas = Files.readAllLines(ARCHIVO_RESPUESTAS);
                for (String linea : lineas) {
                    html.append("<li>").append(linea).append("</li>");
                }
            } else {
                html.append("<li>Aún no hay respuestas registradas.</li>");
            }
        } catch (IOException e) {
            html.append("<li>Error al leer el archivo de respuestas.</li>");
        }

        html.append("</ul></body></html>");
        return html.toString();
    }
}