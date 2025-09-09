import java.util.Collections.emptyMap
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.forEach




//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
fun main() {
    val books = mutableListOf<Book>()
    val persons = mutableListOf<Person>()
    var i: Int = 0
    while (i<25) {
        books.add(Book(
            id = i,
            title = "Капитал",
            author = "Карл Маркс",
            janr = "Фантастика",
            isAvailable = true
        ))
        i++
    }
    persons.add(Person(
        name = "Доменик Декоку",
        dataBirthday = "1.1.2000",
        typedBooks = mutableListOf()
    ))
    start(books, persons)
}


data class Book(
    val id: Int,
    val title: String,
    val author: String,
    val janr: String,
    var isAvailable: Boolean,

    )
data class Person (
    val name: String,
    val dataBirthday: String,
    var typedBooks: MutableList<Book>
)
fun start(books: MutableList<Book>, persons: MutableList<Person>) {
    println("=== Книжная Библиотека ===")
    println("1. Добавить книгу")
    println("2. Добавить читателя")
    println("3. Найти книгу")
    println("4. Выдать книгу")
    println("5. Вернуть книгу")
    println("6. Показать все книги")
    println("7. Выход")
    println("========================")
    println("Введите чет")
    cicle(books, persons)
}

fun cicle(books: MutableList<Book>, persons: MutableList<Person>) {

    val consoleInput = readln()
    if (consoleInput.lowercase() == "чет") {
        println("окак")
        cicle(books, persons)
    }
    when (consoleInput.toIntOrNull()) {
        1 -> addBook(books, persons)
        2 -> addPerson(books, persons)
        3 -> searchBook(books, persons)
        4 -> outputBook(books, persons)
        5 -> inputBook(books,  persons)
        6 -> allBook(books,  persons)
        7 -> {
            println("Ну ок, бывай")
            return
        }
        else -> {
            println("Чо")
            cicle(books, persons)
        }
    }
}

fun unicBooks(books: MutableList<Book>, isAvailable: Boolean, persons: MutableList<Person>) : MutableMap<Int, Pair<Pair<String, String>, Int>> {

    val allUniqueBooks: Map<Pair<String, String>, List<Book>>
    if (isAvailable){
        allUniqueBooks = books.filter { it.isAvailable }.groupBy { it.title to it.author }
    }
    else{
        allUniqueBooks = books.filter { !it.isAvailable }.groupBy { it.title to it.author }
    }
    if (allUniqueBooks.isEmpty()){
        println("Такой книги нет, начните с начала\nНажмите любую кнопку что бы продолжить")
        readln()
        start(books,persons)

    }
    var result = mutableMapOf<Int, Pair<Pair<String, String>, Int>>() //ВААй короче тут mutableMapOf<порядковый номер списка(1),Pair<Pair<название, автор>, количество книг>
    var i = 1
    allUniqueBooks.forEach { (key, value) ->
        val (title, author) = key
        result[i]= key to value.size
        println("$i.$title, $author: \n\t доступно(${value.size})")
        i++
    }

    return result
}
fun unicPerson(persons: MutableList<Person>): MutableMap<Int, Triple<String, String, Int>> {
    if (persons.isEmpty()) {
        println("Нет чет пользователей \nНажмите любую кнопку чтобы продолжить")
        readln()
        return emptyMap()
    }

    val result = mutableMapOf<Int, Triple<String, String, Int>>()
    var i = 1
    persons.forEach { person ->
        result[i] = Triple(person.name, person.dataBirthday, person.typedBooks.size)
        println("$i. ${person.name}, ${person.dataBirthday} (книг: ${person.typedBooks.size})")
        i++
    }

    return result
}


fun allBook(books: MutableList<Book>,  persons: MutableList<Person>): MutableList<Book> {

    println("Список книг доступных для выдачи:\n")
    unicBooks(books, true, persons)

    readln()
    start(books,persons)
    return books
}

fun menuBooksOutputAndInput(typedBook: MutableMap<Int, Pair<Pair<String, String>, Int>>): Int {
    println("Введите число")
    var selectedBook: Int?
    do {
        selectedBook = readln().toIntOrNull()
        if (selectedBook == null) {
            println("Пожалуйста, введите число")
        } else if (!typedBook.containsKey(selectedBook)) {
            println("Такого номера \"$selectedBook\" нет в списке")
            selectedBook = null
        }
    }
    while (selectedBook == null)
    return selectedBook
}
fun menuPersonsOutputAndInput(typedPerson: MutableMap<Int, Triple<String, String, Int>>): Int {
    println("Введите число")
    var selectedPerson: Int?
    do {
        selectedPerson = readln().toIntOrNull()
        if (selectedPerson == null) {
            println("Пожалуйста, введите число")
        } else if (!typedPerson.containsKey(selectedPerson)) {
            println("Такого номера \"$selectedPerson\" нет в списке")
            selectedPerson = null
        }
    }
    while (selectedPerson == null)
    return selectedPerson
}

fun inputBook(books: MutableList<Book>, persons: MutableList<Person>){
    println("выберите пользователя\n")
    val typedPerson = unicPerson(persons)

    if (typedPerson.isEmpty()) {
        println("\nНет такого пользователся\n\n")
        inputBook(books,persons)}

    val selectedPerson = menuPersonsOutputAndInput(typedPerson)
    val selectedPersonName = typedPerson[selectedPerson]!!.first
    val thisPerson = persons.firstOrNull { it.name == selectedPersonName }

    if (thisPerson == null) {
        println("Произошла ошибка, пользователь не найден.")
        start(books, persons)
        return
    }

    if (thisPerson.typedBooks.isEmpty()) {
        println("У вас ${thisPerson.name} нет книг для возврата.")
        println("Нажмите любую кнопку, чтобы вернуться в меню.")
        readln()
        start(books, persons)
        return
    }
    println("\nВыберите книгу которую хотите вернуть: \n")
    val typedBook = unicBooks(books, false, persons)
    val selectedBook = menuBooksOutputAndInput(typedBook)
    val (title, author) = typedBook[selectedBook]!!.first
    val bookToOutput = books.firstOrNull { it.title == title && it.author == author && !it.isAvailable }
    bookToOutput?.isAvailable = true
    println("Вы успешно вернули книгу!!")
    println("Нажмите любую кнопу что бы вернуться в меню!")
    readln()
    start(books,persons)
}



fun outputBook(books: MutableList<Book>, persons: MutableList<Person>) {
    println("выберите пользователя\n")
    val typedPerson = unicPerson(persons)

    if (typedPerson.isEmpty()) {
        println("\nНет такого пользователся\n\n")
        inputBook(books,persons)}

    val selectedPerson = menuPersonsOutputAndInput(typedPerson)
    val selectedPersonName = typedPerson[selectedPerson]!!.first
    val thisPerson = persons.firstOrNull { it.name == selectedPersonName }

    if (thisPerson == null) {
        println("Произошла ошибка, пользователь не найден.")
        start(books, persons)
        return
    }




    println("Выберите книгу которую хотите взять: \n")
    val typedBook = unicBooks(books, true, persons)
    val selectedBook = menuBooksOutputAndInput(typedBook)
    val (title, author) = typedBook[selectedBook]!!.first
    val bookToOutput = books.firstOrNull { it.title == title && it.author == author && it.isAvailable }
    bookToOutput?.isAvailable = false
    bookToOutput?.let { thisPerson.typedBooks.add(it) }
    println("Книга успешно выдана!!")
    println("Нажмите любую кнопу что бы вернуться в меню!")
    readln()
    start(books,persons)
}

fun searchBook(books: MutableList<Book>, persons: MutableList<Person>) {
    println("\n=== Поиск Книг ===")
    println("1. Поиск по названию")
    println("2. Поиск по автору")
    println("3. Поиск по жанру")
    println("4. Вернуться в главное меню")
    println("====================")
    print("Выберите критерий поиска: ")

    val choice = readln()
    var foundSomething = false

    when (choice.toIntOrNull()) {
        1 -> {
            print("Введите название для поиска: ")
            val query = readln()
            val foundBooks = books.filter { it.title.contains(query, ignoreCase = true) }
            if (foundBooks.isNotEmpty()) {
                println("Вот что удалось найти:")
                foundBooks.forEach { book ->
                    val status = if (book.isAvailable) "Доступна" else "На руках"
                    println("- \"${book.title}\" автора ${book.author} (Статус: $status)")
                }
                foundSomething = true
            }
        }
        2 -> {
            print("Введите автора для поиска: ")
            val query = readln()
            val foundBooks = books.filter { it.author.contains(query, ignoreCase = true) }
            if (foundBooks.isNotEmpty()) {
                println("Вот что удалось найти:")
                foundBooks.forEach { book ->
                    val status = if (book.isAvailable) "Доступна" else "На руках"
                    println("- \"${book.title}\" автора ${book.author} (Статус: $status)")
                }
                foundSomething = true
            }
        }
        3 -> {
            print("Введите жанр для поиска: ")
            val query = readln()
            val foundBooks = books.filter { it.janr.contains(query, ignoreCase = true) }
            if (foundBooks.isNotEmpty()) {
                println("Вот что удалось найти:")
                foundBooks.forEach { book ->
                    val status = if (book.isAvailable) "Доступна" else "На руках"
                    println("- \"${book.title}\" автора ${book.author} (Статус: $status)")
                }
                foundSomething = true
            }
        }
        4 -> {
            start(books, persons)
            return
        }
        else -> {
            println("Чо? ")
            searchBook(books, persons)
            return
        }
    }

    if (!foundSomething) {
        println("Ничего не найдено.")
    }

    println("\nНажмите любую кнопку, чтобы вернуться в главное меню.")
    readln()
    start(books, persons)
}

fun addPerson(books: MutableList<Book>, persons: MutableList<Person>): Nothing? {
    println("Введите имя читателя: ")
    val inputName = readln()
    val existPerson = persons.firstOrNull {it.name == inputName}
    if (existPerson != null) {
        println("Пользователь уже существует")
        start(books, persons)
        return existPerson as Nothing
    }
    persons.add(Person(
        name = inputName,
        dataBirthday = "inputData",
        typedBooks = mutableListOf(),
    ))
    println("Читатель добавлен")
    start(books, persons)
    return persons as Nothing
}


fun addBook(books: MutableList<Book>, persons: MutableList<Person>) {
    println("Введите название")
    val title = readln()
    println("Введите автора")
    val author = readln()
    println("Введите жанр")
    val janr = readln()
    println("Введите количество")
    val count: Int? = readln().toIntOrNull()
    if(title.isEmpty()|| author.isEmpty()|| janr.isEmpty() || count == null){
        println("Похоже вы что то пропустили, давайте с начала \n\n")
        addBook(books,  persons)
    }
    var i: Int = 0
    while (i< count!!) {
        books.add(Book(
            id = i,
            title = title,
            author = author,
            janr = janr,
            isAvailable = true
        ))
        i++
    }
    println("Книги успешно добавлены $i")
    start(books,persons)
}