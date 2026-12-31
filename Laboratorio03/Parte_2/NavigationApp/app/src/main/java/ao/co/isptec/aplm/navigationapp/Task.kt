package ao.co.isptec.aplm.navigationapp

data class Task(
    val id: Int,
    val title: String,
    val description: String,
    val details: String
)

val sampleTasks = listOf(
    Task(1, "Rever Kotlin", "Rever a sintaxe básica", "Estudar val/var, funções e classes de dados antes do laboratório."),
    Task(2, "Laboratório 3", "Concluir a Parte 2", "Implementar a calculadora, a navegação e a aplicação de notas."),
    Task(3, "Ler sobre Compose", "Documentação oficial", "Ler a secção de estado em Compose: remember e mutableStateOf."),
    Task(4, "Preparar memorando", "Redigir o relatório", "Recolher os screenshots e descrever cada exercício."),
    Task(5, "Actualizar repositório", "Fazer commit e push", "Registar cada etapa com a convenção de commits do repositório.")
)

fun findTask(id: Int): Task? = sampleTasks.find { it.id == id }
