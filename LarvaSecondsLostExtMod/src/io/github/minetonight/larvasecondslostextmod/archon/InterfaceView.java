package io.github.minetonight.larvasecondslostextmod.archon;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * A view of one of Scelight's objects that answers some methods itself and hands all others on to the object. Scelight's replay interfaces
 * have up to 45 methods and the adapter of {@link ArchonGame} changes a handful, so the views are dynamic proxies.
 */
final class InterfaceView implements InvocationHandler {

    /** An answer that depends on the arguments, or that must not be computed before it is asked for. */
    interface Answer {
        Object answer( Object[] args );
    }

    private final Class< ? > type;

    private final Object target;

    private final Map< String, Object > answers;

    private InterfaceView( final Class< ? > type, final Object target, final Map< String, Object > answers ) {
        this.type = type;
        this.target = target;
        this.answers = answers;
    }

    /**
     * @param type the interface to view
     * @param target the object behind the view; null if Scelight has none, then only the answers work
     * @param answers by method name: the value to return, or an {@link Answer}
     * @param more further interfaces of the view
     * @return the view
     */
    static < T > T of( final Class< T > type, final T target, final Map< String, Object > answers, final Class< ? >... more ) {
        final Set< Class< ? > > interfaces = new LinkedHashSet<>();
        interfaces.add( type );
        interfaces.addAll( Arrays.asList( more ) );
        return type.cast( Proxy.newProxyInstance( InterfaceView.class.getClassLoader(), interfaces.toArray( new Class< ? >[ interfaces.size() ] ),
                new InterfaceView( type, target, answers ) ) );
    }

    @Override
    public Object invoke( final Object proxy, final Method method, final Object[] args ) throws Throwable {
        if ( method.getDeclaringClass() == Object.class )
            return ofObject( proxy, method.getName(), args );
        if ( answers.containsKey( method.getName() ) ) {
            final Object answer = answers.get( method.getName() );
            return answer instanceof Answer ? ( (Answer) answer ).answer( args ) : answer;
        }
        if ( target == null )
            throw new IllegalStateException( type.getSimpleName() + '.' + method.getName()
                    + "() is unknown: Scelight could not process this archon replay." );
        try {
            return method.invoke( target, args );
        } catch ( final InvocationTargetException e ) {
            throw e.getCause();
        }
    }

    private Object ofObject( final Object proxy, final String method, final Object[] args ) {
        if ( "equals".equals( method ) )
            return Boolean.valueOf( proxy == args[ 0 ] );
        if ( "hashCode".equals( method ) )
            return Integer.valueOf( System.identityHashCode( proxy ) );
        return "view of " + ( target == null ? type.getSimpleName() : target );
    }
}
