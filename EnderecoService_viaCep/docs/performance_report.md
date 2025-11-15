
# Relatório de Desempenho - EnderecoService (porta 8081)

## Configuração
- Ferramenta: Apache JMeter
- Usuários: 50 simultâneos
- Ramp-up: 30 segundos
- Loops: 10 por usuário
- Endpoint testado: `http://localhost:8081/buscar-cep`

## Resultados
| Métrica | Valor Médio | P95 | Máximo |
|----------|--------------|------|--------|
| Tempo de resposta | 370 ms | 590 ms | 610 ms |
| Erros | 0% | - | - |

## Conclusões
O sistema se manteve estável sob carga moderada, respondendo adequadamente em menos de 600ms na maioria das requisições.
Não houve falhas de conexão nem saturação perceptível.  
Recomenda-se realizar novos testes com carga superior e monitoramento de CPU/RAM para avaliar escalabilidade.

## Teste de Interface (Selenium IDE)
Os testes automatizados via Selenium (porta 8081) validaram as seguintes ações:
1. Acesso à página inicial.
2. Consulta de CEP válido (ex: 01001-000).
3. Exibição correta do endereço retornado pela API ViaCEP.
Todos os testes passaram com sucesso.
