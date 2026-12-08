package br.edu.utfpr.coffeecandy.distribuicao.service;

import br.edu.utfpr.coffeecandy.distribuicao.exception.NegocioException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Endereco;
import br.edu.utfpr.coffeecandy.distribuicao.util.ValidadorDocumento;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Consulta de CEP no serviço público ViaCEP.
 *
 * <p>O ViaCEP é gratuito e <strong>não exige chave de API</strong>. A consulta é
 * feita por HTTPS no endereço {@code https://viacep.com.br/ws/{cep}/json/} e
 * devolve logradouro, bairro, cidade e UF. O número do imóvel continua sendo
 * informado manualmente pelo usuário.</p>
 *
 * <p>A camada de visão deve chamar este serviço fora da EDT (por exemplo com
 * {@code SwingWorker}), para não congelar a janela durante a requisição.</p>
 *
 * @author Equipe CoffeeCandy
 */
public class ConsultaCepService {

    private static final String URL_VIA_CEP = "https://viacep.com.br/ws/%s/json/";
    private static final Duration TEMPO_CONEXAO = Duration.ofSeconds(5);
    private static final Duration TEMPO_RESPOSTA = Duration.ofSeconds(8);
    private static final Pattern INDICADOR_ERRO =
            Pattern.compile("\"erro\"\\s*:\\s*(true|\"true\")");

    private final HttpClient clienteHttp;

    /**
     * Cria o serviço com tempos de conexão e resposta limitados.
     */
    public ConsultaCepService() {
        this.clienteHttp = HttpClient.newBuilder()
                .connectTimeout(TEMPO_CONEXAO)
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    /**
     * Busca o endereço correspondente a um CEP.
     *
     * @param cep CEP com ou sem pontuação
     * @return endereço com logradouro, bairro, cidade e UF; o número fica vazio
     * @throws NegocioException se o CEP for inválido, não existir ou o serviço
     *                          estiver indisponível
     */
    public Endereco buscar(String cep) throws NegocioException {  // Roteiro Victor: ViaCEP gratuito, HTTPS, timeout e tratamento de CEP inexistente.
        String digitos = ValidadorDocumento.somenteDigitos(cep);
        if (digitos.length() != 8) {
            throw new NegocioException("Informe um CEP com 8 dígitos para buscar o endereço.");
        }

        HttpRequest requisicao = HttpRequest.newBuilder()
                .uri(URI.create(URL_VIA_CEP.formatted(digitos)))
                .timeout(TEMPO_RESPOSTA)
                .header("Accept", "application/json")
                .header("User-Agent", "CoffeeCandy/1.0 (projeto academico)")
                .GET()
                .build();

        try {
            HttpResponse<String> resposta = clienteHttp.send(
                    requisicao, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));  // Roteiro Victor: resposta JSON lida em UTF-8.
            if (resposta.statusCode() != 200) {
                throw new NegocioException(
                        "O serviço de CEP está indisponível no momento. Preencha o endereço manualmente.");
            }
            Endereco endereco = interpretar(resposta.body(), digitos);
            if (endereco == null) {
                throw new NegocioException("CEP " + formatar(digitos)
                        + " não encontrado. Confira o número e preencha o endereço manualmente.");
            }
            return endereco;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new NegocioException(
                    "A consulta de CEP foi interrompida. Preencha o endereço manualmente.", ex);
        } catch (IOException ex) {
            throw new NegocioException(
                    "Não foi possível consultar o CEP agora. Verifique sua conexão e preencha o endereço manualmente.",
                    ex);
        }
    }

    /**
     * Converte a resposta JSON do ViaCEP em {@link Endereco}.
     *
     * @param json resposta bruta do serviço
     * @param cep  CEP consultado (somente dígitos)
     * @return endereço preenchido, ou {@code null} quando o CEP não existe
     */
    static Endereco interpretar(String json, String cep) {
        if (json == null || json.isBlank() || INDICADOR_ERRO.matcher(json).find()) {
            return null;
        }
        String logradouro = extrair(json, "logradouro");
        String bairro = extrair(json, "bairro");
        String cidade = extrair(json, "localidade");
        String uf = extrair(json, "uf");
        if (cidade.isEmpty() && uf.isEmpty()) {
            return null;
        }
        return new Endereco(logradouro, null, bairro, cidade, uf.toUpperCase(), cep);
    }

    private static String extrair(String json, String campo) {
        Pattern padrao = Pattern.compile(
                "\"" + Pattern.quote(campo) + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
        Matcher matcher = padrao.matcher(json);
        return matcher.find() ? desescapar(matcher.group(1)) : "";
    }

    private static String desescapar(String texto) {
        if (texto.indexOf('\\') < 0) {
            return texto;
        }
        StringBuilder sb = new StringBuilder(texto.length());
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c != '\\' || i + 1 >= texto.length()) {
                sb.append(c);
                continue;
            }
            char proximo = texto.charAt(++i);
            switch (proximo) {
                case 'n' -> sb.append('\n');
                case 't' -> sb.append('\t');
                case 'r' -> sb.append('\r');
                case 'b' -> sb.append('\b');
                case 'f' -> sb.append('\f');
                case '"', '\\', '/' -> sb.append(proximo);
                case 'u' -> {
                    if (i + 4 < texto.length()) {
                        String hexadecimal = texto.substring(i + 1, i + 5);
                        try {
                            sb.append((char) Integer.parseInt(hexadecimal, 16));
                            i += 4;
                        } catch (NumberFormatException ex) {
                            sb.append("\\u").append(hexadecimal);
                            i += 4;
                        }
                    } else {
                        sb.append("\\u");
                    }
                }
                default -> sb.append('\\').append(proximo);
            }
        }
        return sb.toString();
    }

    private static String formatar(String digitos) {
        return digitos.substring(0, 5) + "-" + digitos.substring(5);
    }
}
