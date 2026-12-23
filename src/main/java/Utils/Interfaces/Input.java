package Utils.Interfaces;

import Utils.Interfaces.Implementation.InputImpl;
import Utils.WrapperWebElementImpl.WrapperWebElement;
import Utils.annotation.ImplementedBy;

@ImplementedBy(InputImpl.class)
public interface Input extends WrapperWebElement {

    /**
     * Simulates user typing character by character into the input element.
     */
    void simulateUserTyping(String text);
}
