package de.bytestore.system.components.system;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.HasSize;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

/**
 * The {@code StatisticsCard} class represents a UI component for displaying a statistic encapsulated
 * with a title, an icon or image, and a progress bar.
 *
 * This component extends {@link Composite} using a {@link VerticalLayout} as its underlying layout.
 * It implements {@link HasSize}, allowing it to manage its size properties.
 * The structure of this component includes:
 * - A title section, represented by {@link StatisticsCardTitle}, which contains an icon or image and a title text.
 * - A progress section, represented by {@link StatisticsProcess}, which includes a progress bar.
 *
 * The {@code StatisticsCard} class provides methods for updating the title text, icon, image, progress value,
 * and other progress bar attributes dynamically.
 */
@CssImport("./src/system/jmix-system.css")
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

        getContent().addClassName("statistics-card");
        getContent().add(titleComponent, progressComponent);
    }

    /**
     * Initializes and configures the content layout for the component.
     *
     * The layout's items are centered, and its width is set to full.
     *
     * @return a VerticalLayout instance configured with alignment set to center and width set to full
     */
    @Override
    protected VerticalLayout initContent() {
        VerticalLayout content = super.initContent();

        content.setAlignItems(FlexComponent.Alignment.CENTER);
        content.setWidthFull();

        return content;
    }

    /**
     * Sets the title text of the statistics card.
     *
     * @param title the new title text to be displayed
     */
    public void setTitle(String title) {
        titleComponent.getTitle().setText(title);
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
     * Updates the source URL or path of the image displayed in the title of the statistics card.
     *
     * @param imageSrc the URL or path to the image to be displayed in the title
     */
    public void setImage(String imageSrc) {
        titleComponent.setImage(imageSrc);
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

    /**
     * Sets the tooltip text for the progress bar of the statistics card.
     *
     * @param text the text to be displayed as a tooltip for the progress bar
     */
    public void setProgressTooltip(String text) {
        progressComponent.setTooltip(text);
    }

    /**
     * Sets the progress value of the progress bar and adjusts its color theme
     * based on the value in the statistics card.
     *
     * If the progress value is less than 0.8, the progress bar's theme is set to "success".
     * Otherwise, the theme is set to "error".
     *
     * @param progress the progress value to set, must be a double between 0.0 and 1.0
     */
    public void setProgressColored(double progress) {
        progressComponent.setProgressColored(progress);
    }

    /**
     * Sets the indeterminate state of the progress bar in the statistics card.
     *
     * When the progress bar is set to an indeterminate state, it displays a continuous animation
     * to indicate ongoing activity without showing any specific progress value or completion percentage.
     *
     * @param indeterminate true to set the progress bar to an indeterminate state; false to disable it
     */
    public void setProgressIndeterminate(boolean indeterminate) {
        progressComponent.setIndeterminate(indeterminate);
    }
}
