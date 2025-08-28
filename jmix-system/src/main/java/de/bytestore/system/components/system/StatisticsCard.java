package de.bytestore.system.components.system;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.HasSize;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

public class StatisticsCard extends Composite<VerticalLayout> implements HasSize {
    private final StatisticsCardTitle titleComponent;
    private final StatisticsProcess progressComponent;

    /**
     * Constructs a StatisticsCard component with the provided icon and title.
     *
     * @param icon  the icon to be displayed in the title of the statistics card
     * @param title the text to be displayed as the title of the statistics card
     */
    public StatisticsCard(Icon icon, String title) {
        titleComponent = new StatisticsCardTitle(icon, title);
        progressComponent = new StatisticsProcess();

        getContent().add(titleComponent);
    }

    @Override
    protected VerticalLayout initContent() {
        VerticalLayout content = super.initContent();
        content.setAlignItems(FlexComponent.Alignment.CENTER);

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
