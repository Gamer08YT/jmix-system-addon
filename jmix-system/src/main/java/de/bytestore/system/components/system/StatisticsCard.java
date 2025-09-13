package de.bytestore.system.components.system;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.HasSize;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

public class StatisticsCard extends Composite<VerticalLayout> implements HasSize {
    private final StatisticsCardTitle titleComponent;
    private final StatisticsProcess progressComponent;

    /**
     * Constructs a new instance of {@code StatisticsCard}.
     *
     * The constructor initializes the statistics card with a default title and icon
     * using the {@link StatisticsCardTitle} component, and a default progress bar
     * using the {@link StatisticsProcess} component.
     * The components are added to the card's content layout.
     */
    public StatisticsCard() {
        titleComponent = new StatisticsCardTitle(VaadinIcon.INFO.create(), "Unknown");
        progressComponent = new StatisticsProcess();

        getContent().add(new H1("Test"), titleComponent, progressComponent);
    }

    @Override
    protected VerticalLayout initContent() {
        VerticalLayout content = super.initContent();
        content.setAlignItems(FlexComponent.Alignment.CENTER);

        content.add(new H1("Test"));

        return content;
    }

    /**
     * Sets the title text of the statistics card.
     *
     * @param title the new title text to be displayed
     */
    public void setTitle(String title) {
        titleComponent.getTitle();
    }

    /**
     * Updates the icon displayed in the title of the statistics card.
     *
     * @param icon the new icon to be set for the title of the statistics card
     */
    public void setIcon(String icon) {
        titleComponent.getIcon().setIcon(icon);
    }

    /**
     * Sets the progress value of the progress bar component.
     *
     * @param progress the progress value to be displayed, as a double between 0.0 and 1.0
     */
    public void setProgress(double progress) {
        progressComponent.getProgressBar().setValue(progress);
    }

    /**
     * Sets the maximum value of the progress bar component.
     *
     * @param max the maximum value to be set for the progress bar
     */
    public void setMax(double max) {
        progressComponent.getProgressBar().setMax(max);
    }

    /**
     * Sets the minimum value of the progress bar component.
     *
     * @param min the minimum value to be set for the progress bar
     */
    public void setMin(double min) {
        progressComponent.getProgressBar().setMin(min);
    }


}
