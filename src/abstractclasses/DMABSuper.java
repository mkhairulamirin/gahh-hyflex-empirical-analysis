package abstractclasses;

import java.util.ArrayList;
import java.util.List;

public abstract class DMABSuper {
    private List<CreditDMABSuper> creditList = new ArrayList<>();
    
    public void restartBandit() {
        for (CreditDMABSuper crd : creditList) {
            crd.resetIndicators();
        }
    }
}
