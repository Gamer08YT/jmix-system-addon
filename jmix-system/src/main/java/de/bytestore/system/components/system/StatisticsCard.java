package de.bytestore.system.components.system;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.HasSize;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

@CssImport("./src/system/jmix-system.css")
public class StatisticsCard extends Composite<Details> implements HasSize {
    private final StatisticsCardWrapper cardWrapper;
    private final HorizontalLayout title;
    private final Span titleText;
    private final Icon titleIcon;

    public StatisticsCard() {
        cardWrapper = new StatisticsCardWrapper();
        title = new HorizontalLayout();

        // Define Title Objects.
        titleText = new Span("Unknown");
        titleIcon = new Icon("vaadin", "info");

        // Add Icon and Text to Title Wrapper.
        title.add(titleIcon, titleText);


        getContent().add(cardWrapper);
    }

    @Override
    protected Details initContent() {
        Details content = super.initContent();

        content.setThemeName("filled");
        content.setSummary(title);

        return content;
    }

    /**
     * Sets the title text of the statistics card.
     *
     * @param title the new title text to be displayed
     */
    public void setTitle(String title) {
        titleText.setText(title);
    }

    /**
     * Updates the icon displayed in the title of the statistics card.
     *
     * @param icon the new icon to be set for the title of the statistics card
     */
    public void setIcon(String icon) {
        titleIcon.setIcon(icon);
    }

    /**
     * Sets the progress value of the progress bar component.
     *
     * @param progress the progress value to be displayed, as a double between 0.0 and 1.0
     */
    public void setProgress(double progress) {
        cardWrapper.setProgress(progress);
    }

    /**
     * Sets the maximum value of the progress bar component.
     *
     * @param max the maximum value to be set for the progress bar
     */
    public void setMax(double max) {
        cardWrapper.setMax(max);
    }

    /**
     * Sets the minimum value of the progress bar component.
     *
     * @param min the minimum value to be set for the progress bar
     */
    public void setMin(double min) {
        cardWrapper.setMin(min);
    }

}
