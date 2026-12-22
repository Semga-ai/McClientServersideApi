package name.modid.clientServersideApi.example

//
//  Простой интерфейс для полиморфизма вида hashSetOf<TestInit>() или любой другой коллекции не вида Map. В целом можно и использовать обычный конструктор
//
interface TestInit {
    fun init()
}