package eduplatform.presentation.worker;

import javax.swing.SwingWorker;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
public final class BackgroundTask<T> extends SwingWorker<T,Void>{
    private final Callable<T> task;private final Consumer<T> success;private final Consumer<Throwable> failure;
    public BackgroundTask(Callable<T> task,Consumer<T> success,Consumer<Throwable> failure){this.task=task;this.success=success;this.failure=failure;}
    protected T doInBackground()throws Exception{return task.call();}
    protected void done(){try{success.accept(get());}catch(Exception e){failure.accept(e.getCause()==null?e:e.getCause());}}
}
