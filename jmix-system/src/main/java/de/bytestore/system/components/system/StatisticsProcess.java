package de.bytestore.system.components.system;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.shared.Tooltip;

/**
 * A component for displaying a statistics process with a progress bar.
 *
 * This component extends {@link Composite} with a {@link VerticalLayout} as its content,
 * and provides a centrally aligned layout encapsulating a {@link ProgressBar}.
 */
public class StatisticsProcess extends Composite<VerticalLayout> {

    private final ProgressBar cardProgress;

    public StatisticsProcess() {
        cardProgress = new ProgressBar();

        cardProgress.setHeight("0.5rem");

        getContent().add(cardProgress);
    }

    /**
     * Initializes and configures the content layout for the component.
     *
     * The content layout's items are aligned to the center.
     *
     * @return a VerticalLayout instance configured with centered alignment
     */
    @Override
    protected VerticalLayout initContent() {
        VerticalLayout content = super.initContent();
        content.setAlignItems(FlexComponent.Alignment.CENTER);

        return content;
    }

    /**
     * Retrieves the {@link ProgressBar} used to display the progress in the statistics process.
     *
     * @return the progress bar instance associated with this statistics process
     */
    public ProgressBar getProgressBar() {
        return cardProgress;
    }

    /**
     * Sets the color of the progress bar displayed in the statistics process.
     *
     * @param hex the hexadecimal color value to apply to the progress bar
     */
    public void setColor(String hex) {
        cardProgress.getStyle().set("color", hex);
    }

    /**
     * Sets the tooltip text for the progress bar in the statistics process.
     *
     * @param text the text to be displayed as a tooltip for the progress bar
     */
    public void setTooltip(String text) {
        Tooltip.forComponent(cardProgress).setText(text);
    }

    /**
     * Sets the progress value for the progress bar and adjusts the color theme based on the value.
     *
     * If the progress value is less than 0.8, the progress bar's theme is set to "success".
     * Otherwise, the theme is set to "error".
     *
     * @param progress the progress value to set, must be a double between 0.0 and 1.0
     */
    public void setProgressColored(double progress) {
        cardProgress.setValue(progress);

        if (progress < 0.8) {
            cardProgress.setThemeName("success");
        } else {
            cardProgress.setThemeName("error");
        }
    }

    /**
     * Sets the indeterminate state of the progress bar.
     *
     * When the progress bar is set to an indeterminate state, it does not display a specific progress value
     * but instead shows a continuous animation, indicating ongoing activity without a defined completion percentage.
     *
     * @param indeterminate whether the progress bar should be set to an indeterminate state (true) or not (false)
     */
    public void setIndeterminate(boolean indeterminate) {
        cardProgress.setIndeterminate(indeterminate);
    }
}
