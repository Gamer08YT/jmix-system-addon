package de.bytestore.system.components.system;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

/**
 * A component that represents the title of a statistics card.
 * This component consists of an icon and a title text displayed in a horizontal layout.
 */
public class StatisticsCardTitle extends Composite<HorizontalLayout> {
    private final Span titleText;
    private final Icon titleIcon;

    /**
     * Constructs a StatisticsCardTitle component that displays an icon and a title within a horizontal layout.
     *
     * @param icon  the icon to be displayed in the title of the statistics card
     * @param title the text to be displayed as the title of the statistics card
     */
    public StatisticsCardTitle(Icon icon, String title) {
        titleIcon = icon;
        titleText = new Span(title);

        getContent().add(titleIcon, titleText);
    }

    /**
     * Initializes and configures the content layout for this component.
     *
     * @return a HorizontalLayout with its alignment set to center
     */
    @Override
    protected HorizontalLayout initContent() {
        HorizontalLayout content = super.initContent();
        content.setAlignItems(FlexComponent.Alignment.CENTER);

        return content;
    }

    /**
     * Retrieves the title text component of the statistics card.
     *
     * @return a Span component representing the title text
     */
    public Span getTitle() {
        return titleText;
    }

    /**
     * Retrieves the icon displayed in the title of the statistics card.
     *
     * @return the Icon instance representing the title icon
     */
    public Icon getIcon() {
        return titleIcon;
    }
}
