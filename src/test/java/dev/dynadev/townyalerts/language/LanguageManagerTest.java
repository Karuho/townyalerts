package dev.dynadev.townyalerts.language;
import org.junit.jupiter.api.*; import org.junit.jupiter.api.io.TempDir; import org.junit.jupiter.params.ParameterizedTest; import org.junit.jupiter.params.provider.ValueSource; import java.io.*; import java.nio.file.*; import java.util.*; import static org.junit.jupiter.api.Assertions.*;
class LanguageManagerTest {
 @TempDir Path dir;
 private LanguageManager manager(List<String>warnings){return new LanguageManager(dir.resolve("languages"),resource->{try{Path target=dir.resolve(resource);if(!Files.exists(target)){Files.createDirectories(target.getParent());Files.copy(Path.of("src/main/resources").resolve(resource),target);}}catch(IOException e){throw new RuntimeException(e);}},warnings::add);}
 @ParameterizedTest @ValueSource(strings={"en","EN","En","eN","en-US","EN-US","en_US"}) void languageIsCaseInsensitive(String value){assertEquals("en-us",manager(new ArrayList<>()).load(value).resolved());}
 @Test void simpleEnglishResolvesToEnUs(){assertEquals("en-us",manager(new ArrayList<>()).load("en").resolved());}
 @ParameterizedTest @ValueSource(strings={"es","ES","es-CL","ES-CL","es_CL"}) void simpleSpanishResolvesToEsCl(String value){assertEquals("es-cl",manager(new ArrayList<>()).load(value).resolved());}
 @Test void compoundLocaleResolvesExactly()throws Exception{write("fr-ca.yml","footer: Français\nnew-day:\n  title: Québec\n");assertEquals("fr-ca",manager(new ArrayList<>()).load("FR-CA").resolved());}
 @Test void underscoreLocaleIsNormalized(){assertEquals("es-cl",manager(new ArrayList<>()).load("ES_CL").resolved());}
 @Test void compoundLocaleFallsBackToBaseLanguage()throws Exception{write("fr.yml","footer: Français\n");assertEquals("fr",manager(new ArrayList<>()).load("fr-ca").resolved());}
 @Test void invalidLocaleFallsBackToEnglish(){assertEquals("en-us",manager(new ArrayList<>()).load("../../etc").resolved());}
 @Test void missingLanguageFallsBackToEnglish(){assertEquals("en-us",manager(new ArrayList<>()).load("de-de").resolved());}
 @Test void missingKeyFallsBackToEnglishKey()throws Exception{write("fr.yml","footer: Français\n");var s=manager(new ArrayList<>()).load("fr");assertEquals("💰 Towny daily collection completed",s.messages().newDayTitle());assertEquals("Français",s.messages().footer());}
 @Test void customLanguageFileCanBeLoaded()throws Exception{write("de.yml","footer: DynaDev Deutsch\n");assertEquals("de",manager(new ArrayList<>()).load("de").resolved());}
 @Test void languagePathTraversalIsRejected(){assertThrows(IllegalArgumentException.class,()->LanguageManager.normalize("../en"));}
 @Test void languageSymlinkEscapeIsRejectedIfApplicable()throws Exception{Path outside=dir.resolve("outside.yml");Files.writeString(outside,"footer: outside");Path langs=dir.resolve("languages");Files.createDirectories(langs);try{Files.createSymbolicLink(langs.resolve("fr.yml"),outside);}catch(UnsupportedOperationException|IOException e){return;}assertEquals("en-us",manager(new ArrayList<>()).load("fr").resolved());}
 @Test void reloadChangesLanguage(){LanguageManager m=manager(new ArrayList<>());assertEquals("en-us",m.load("en").resolved());assertEquals("es-cl",m.load("es").resolved());}
 @Test void defaultLanguageIsEnglish(){assertEquals("en-us",manager(new ArrayList<>()).load("en").resolved());}
 @Test void unicodeLanguageDataIsPreserved()throws Exception{write("fr.yml","footer: \"Été, garçon, l'été, Straße 😀\"\n");assertEquals("Été, garçon, l'été, Straße 😀",manager(new ArrayList<>()).load("fr").messages().footer());}
 private void write(String name,String data)throws IOException{Path p=dir.resolve("languages").resolve(name);Files.createDirectories(p.getParent());Files.writeString(p,data);}
}
