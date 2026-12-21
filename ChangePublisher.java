package eduplatform.application.observer;

import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
public final class ChangePublisher {
    private final Set<Runnable> listeners=new CopyOnWriteArraySet<>();
    public void subscribe(Runnable listener){listeners.add(listener);}
    public void unsubscribe(Runnable listener){listeners.remove(listener);}
    public void publish(){for(Runnable listener:listeners)listener.run();}
}
