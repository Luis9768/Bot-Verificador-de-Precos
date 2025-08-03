package com.luis.pricechecker.controller;

// Importações necessárias
import com.luis.pricechecker.service.PriceScraperService; // Importamos nosso "cozinheiro"
import org.springframework.beans.factory.annotation.Autowired; // Para a injeção de dependência
import org.springframework.http.ResponseEntity; // Para dar uma resposta HTTP mais bonita
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

/**
 * @RestController: Transforma esta classe em um controlador de API REST.
 * Ela vai ouvir requisições web e retornar dados (não páginas HTML).
 *
 * @RequestMapping("/api/price"): Define um prefixo para todos os endpoints desta classe.
 * Ou seja, todos os links começarão com http://localhost:8080/api/price
 */
@RestController
@RequestMapping("/api/price")
public class PriceCheckerController {

    // Esta é a parte mágica da Injeção de Dependência do Spring.
    // @Autowired diz ao Spring: "Por favor, encontre o 'Bean' (objeto) do tipo
    // PriceScraperService que você está gerenciando e coloque-o aqui nesta variável".
    // É assim que o "garçom" (Controller) consegue conversar com o "cozinheiro" (Service).
    @Autowired
    private PriceScraperService scraperService;

    /**
     * @GetMapping("/check"): Cria o nosso endpoint.
     * Ele responderá a requisições GET para o caminho /check.
     * O caminho completo será: http://localhost:8080/api/price/check
     *
     * @RequestParam String url: Diz ao Spring para pegar o valor de um parâmetro
     * na URL chamado "url" e colocá-lo na variável 'url' do método.
     * Exemplo: ?url=https://link.da.kabum/...
     */
    @GetMapping("/check")
    public ResponseEntity<String> checkPrice(@RequestParam String url) {

        System.out.println("Recebida requisição para verificar a URL: " + url);

        // AQUI ESTÁ A CHAMADA!
        // O Controller chama o método do Service, passando a URL que recebeu do usuário.
        BigDecimal price = scraperService.scrapePrice(url);

        // Agora, vamos verificar o resultado que o Service nos devolveu.
        if (price != null) {
            // Se o preço não for nulo, significa que o Service teve sucesso.
            String responseMessage = "Preço encontrado: R$ " + price;
            // Retornamos uma resposta de sucesso (HTTP 200 OK) com a mensagem.
            return ResponseEntity.ok(responseMessage);
        } else {
            // Se o preço for nulo, algo deu errado no Service.
            String errorMessage = "Não foi possível encontrar o preço para a URL fornecida. Verifique o link ou os logs do servidor.";
            // Retornamos uma resposta de erro (HTTP 404 Not Found) com a mensagem.
            return ResponseEntity.status(404).body(errorMessage);
        }
    }
}