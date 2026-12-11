# TravelBudget

Aplicação Android para estimar o orçamento de uma viagem.
Indica o destino, as datas e o número de viajantes, regista as despesas e vê quanto custa a viagem no total e por pessoa.

Projeto desenvolvido na HackSprint da Escola Nova Era Tech.

## Funcionalidades

1. **Destino:** definir o nome da viagem, o destino e as datas de partida e regresso.
2. **Grupo e transporte:** indicar o número de viajantes e escolher o transporte principal: avião, carro, autocarro ou comboio.
3. **Despesas:** indicar o custo do transporte principal, adicionar ou remover despesas de transporte, alojamento, comida e atividades, e acompanhar o subtotal.
4. **Resumo:** consultar o total, o valor por pessoa e a distribuição das despesas por categoria. O botão **Novo orçamento** limpa os dados da viagem atual e volta ao início.

Os dados da viagem são mantidos em memória. Esta versão não guarda orçamentos entre sessões (mas futuramente poderá fazê-lo).

## Tecnologias e estrutura

- Kotlin, Android Views com XML e ViewBinding.
- Material 3 para a interface e Navigation Component para a navegação entre ecrãs.
- `domain/model`: modelos da viagem, das despesas e do resultado do orçamento.
- `domain/logic`: `BudgetCalculator`, responsável pelo cálculo do total, do valor por pessoa e dos totais por categoria.
- `presentation`: Fragments dos ecrãs e `BudgetViewModel` partilhado, que expõe o estado da viagem e do orçamento através de LiveData.

## Como executar

1. Clona o repositório e abre a pasta do projeto no Android Studio.
2. Aguarda a sincronização do Gradle.
3. Seleciona a configuração `app` e um emulador ou dispositivo Android.
4. Carrega em **Run**.