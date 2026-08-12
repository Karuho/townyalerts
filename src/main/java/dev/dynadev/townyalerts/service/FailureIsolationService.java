package dev.dynadev.townyalerts.service;
import java.util.function.BiConsumer;
public final class FailureIsolationService {
 private final BiConsumer<String,RuntimeException> failureHandler; public FailureIsolationService(BiConsumer<String,RuntimeException> failureHandler){this.failureHandler=failureHandler;}
 public void execute(String firstName,Runnable first,String secondName,Runnable second){run(firstName,first);run(secondName,second);} private void run(String name,Runnable action){try{action.run();}catch(RuntimeException e){failureHandler.accept(name,e);}}
}
