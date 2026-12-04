package ch.martinelli.edu.hrs.core.ui;

import com.vaadin.flow.i18n.DefaultI18NProvider;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

/**
 * German when the browser prefers German, English for every other locale (NFR-012, OQ-011). English comes first, so
 * it is the default locale.
 */
@Component
public class HrsI18NProvider extends DefaultI18NProvider {

    public HrsI18NProvider() {
        super(List.of(Locale.ENGLISH, Locale.GERMAN));
    }
}
