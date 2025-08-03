// O 'package' declara que esta classe faz parte de um grupo lógico chamado 'service'.
// Isso ajuda a organizar o projeto em camadas (Controller, Service, etc.).
package com.luis.pricechecker.service;

// --- IMPORTAÇÕES ---
// Aqui nós "chamamos" as ferramentas de outras bibliotecas que vamos precisar usar no nosso código.

// Ferramentas da biblioteca Jsoup para fazer o web scraping.
import org.jsoup.Jsoup;                // A classe principal que nos permite conectar a um site.
import org.jsoup.nodes.Document;         // Representa o arquivo HTML inteiro da página, já estruturado.
import org.jsoup.nodes.Element;          // Representa uma única "peça" do HTML, como um <h4> ou um <div>.

// Ferramentas do próprio Spring Framework.
import org.springframework.stereotype.Service; // Anotação crucial que registra esta classe como um serviço gerenciado pelo Spring.

// Ferramentas nativas do Java.
import java.io.IOException;              // Usada para tratar erros que podem ocorrer durante a conexão com a internet.
import java.math.BigDecimal;             // O tipo de dado mais preciso e seguro para trabalhar com valores monetários em Java.

// A anotação @Service diz ao Spring: "Olá, Spring! Eu sou a classe PriceScraperService e sou um componente de serviço.
// Por favor, crie uma instância de mim (um objeto) quando a aplicação iniciar e me mantenha pronto para ser
// usado por outras partes do sistema, como um Controller."
@Service
public class PriceScraperService {

    /**
     * Este é o método principal e público do nosso serviço. Outras classes podem chamá-lo para executar a tarefa de scraping.
     * Ele foi desenhado para receber a URL de um produto e, se tudo der certo, devolver o preço encontrado.
     *
     * @param url A string contendo o endereço completo da página do produto que será analisada.
     * @return Um objeto do tipo BigDecimal com o preço do produto. Se a busca falhar por qualquer motivo, ele retornará null.
     */
    public BigDecimal scrapePrice(String url) {

        // O bloco 'try-catch' é um mecanismo de segurança fundamental. O código que pode dar problema
        // (como conectar à internet) fica dentro do 'try'. Se um erro acontecer, em vez de quebrar o programa,
        // a execução salta para um dos blocos 'catch' correspondentes para tratar o erro de forma controlada.
        try {
            // --- PASSO 1: CONECTAR E BAIXAR O HTML ---
            // Jsoup.connect(url) prepara a conexão para a URL que recebemos como parâmetro.
            // .userAgent(...) é um "disfarce". Ele envia um cabeçalho na requisição que faz nosso bot
            // parecer um navegador comum (Google Chrome, neste caso), o que ajuda a evitar bloqueios simples.
            // .get() efetivamente faz a requisição, baixa todo o código HTML da página e o Jsoup já o organiza
            // em um objeto 'Document', pronto para ser pesquisado.
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36")
                    .get();

            // --- PASSO 2: DEFINIR O ALVO (O SELETOR CSS) ---
            // Esta é a parte mais crítica e específica do site. É a "coordenada" do tesouro.
            // O seletor "h4.text-4xl.text-secondary-500" instrui o Jsoup a procurar por um elemento HTML
            // que seja uma tag <h4> E que tenha, ao mesmo tempo, as classes CSS "text-4xl" e "text-secondary-500".
            // Encontramos este seletor investigando o HTML da página da Kabum com a ferramenta "Inspecionar" do navegador.
            String priceSelector = "h4.text-4xl.text-secondary-500";

            // --- PASSO 3: BUSCAR O ELEMENTO NO HTML ---
            // doc.selectFirst(priceSelector) executa a busca no documento HTML baixado usando o seletor que definimos.
            // 'selectFirst' para assim que encontra o primeiro elemento que corresponde à busca.
            // Se ele encontrar, retorna o elemento. Se não encontrar NADA, ele retorna 'null'.
            Element priceElement = doc.selectFirst(priceSelector);

            // --- PASSO 4: VERIFICAR, EXTRAIR E LIMPAR O DADO ---
            // Este 'if' é nossa verificação de segurança. O código dentro dele só executa se 'priceElement' NÃO for 'null',
            // ou seja, apenas se o nosso seletor teve sucesso em encontrar o elemento do preço.
            if (priceElement != null) {

                // .text() é um método do Jsoup que extrai o conteúdo de texto puro de dentro do elemento,
                // ignorando todas as tags HTML. Ex: de "<h4>R$ 159,99</h4>" ele pega apenas "R$ 159,99".
                String priceText = priceElement.text();
                // Este log é para depuração. Imprimimos o texto exatamente como ele veio do site para podermos ver
                // se há espaços, símbolos ou caracteres inesperados. Os colchetes ajudam a visualizar espaços no início/fim.
                System.out.println("Texto extraído do site: [" + priceText + "]");

                // Esta é a etapa de "limpeza de dados" (Data Cleaning), uma tarefa muito comum.
                // Nosso objetivo é transformar a string "R$ 159,99" em "159.99", que é um formato que o BigDecimal entende.
                String cleanPriceText = priceText
                        .replaceAll("[^0-9,]", "") // Usando uma Expressão Regular (Regex), removemos TUDO que NÃO for (^) um dígito de 0 a 9 ou uma vírgula.
                        .replace(",", ".");          // Depois da limpeza, a única pontuação que pode ter sobrado é a vírgula, que trocamos por um ponto.

                // Outro log de depuração para vermos o resultado da limpeza.
                System.out.println("Texto limpo para conversão: [" + cleanPriceText + "]");

                // Mais uma validação: se, após a limpeza, a string ficou vazia, algo deu muito errado.
                // Evitamos um erro retornando null neste caso.
                if (cleanPriceText.isEmpty()) {
                    System.err.println("A string do preço ficou vazia após a limpeza. O seletor pode ter pego um elemento vazio.");
                    return null;
                }

                // --- PASSO 5: CONVERTER E RETORNAR O RESULTADO FINAL ---
                // 'new BigDecimal(cleanPriceText)' finalmente cria o objeto numérico a partir da nossa string limpa.
                // Este é o "prato pronto" que nosso serviço devolve para quem o chamou (o Controller).
                return new BigDecimal(cleanPriceText);

            } else {
                // Este 'else' é executado se o 'if (priceElement != null)' for falso, ou seja, se o seletor não encontrou nada.
                // Imprimimos uma mensagem de erro clara no console para sabermos exatamente qual foi o problema e qual seletor falhou.
                System.err.println("Preço não encontrado na página. Verifique o seletor CSS: " + priceSelector);
                // Retornamos 'null' para sinalizar ao Controller que a operação falhou.
                return null;
            }

            // --- BLOCOS DE TRATAMENTO DE ERRO (CATCH) ---

        } catch (IOException e) {
            // Este bloco captura erros de rede: site fora do ar, URL inválida, sem conexão com a internet, etc.
            System.err.println("Erro de conexão (IO) ao acessar a URL: " + url);
            e.printStackTrace(); // Imprime o "stack trace" completo do erro, que é muito útil para depuração avançada.
            return null; // Sinaliza a falha retornando null.

        } catch (NumberFormatException e) {
            // Este bloco captura um erro que acontece se tentarmos criar um BigDecimal com uma string que não é um número válido
            // (ex: "159.99.99" ou "texto"). Isso pode acontecer se nossa lógica de limpeza falhar.
            System.err.println("Erro ao converter o texto do preço para número. A string limpa não era um número válido.");
            e.printStackTrace();
            return null; // Sinaliza a falha retornando null.
        }
    }
}