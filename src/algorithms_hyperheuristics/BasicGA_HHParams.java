package algorithms_hyperheuristics;

import main.DOE_DMABParams;

public class BasicGA_HHParams {
    boolean mixpoint = false;
    boolean singlepoint = false;
    boolean multipoint = false;
    public boolean iterphase = false;
    boolean noiterphase = false;
    boolean singlels = false;
    boolean multils = false;
    public boolean hillclimbls = false;
    public boolean rndheu = false;
    boolean rwsheu = false;
    boolean tnmtheu = false;
    public boolean tnmtpopeval = false;
    boolean allpopeval = false;
    boolean nolearn = false;
    boolean onlearn = false;
    boolean offlearn = false;
    public boolean offlearngmxthree = false;
    boolean mixlearn = false;
    boolean tabuheu = false;
    public boolean tabusoln = false;
    boolean notabu = false;
    public boolean fitnessmeasure = false;
    public boolean improvemeasure = false;
    public boolean foundbestmeasure = false;
    public boolean isUseUpdAlpha = false;
    public boolean rewardpenaltyupdscheme = false;
    public boolean rewardinactionupdscheme = false;
    public boolean rewardepsilonpenaltyupdscheme = false;
    public boolean stochasticaccept = false;
    public boolean thresholdaccept = false;
    public boolean basicaccept = false;
    public boolean allaccept = false;
    boolean thresholdrestart = false;
    public boolean stochasticrestart = false;
    public boolean norestart = false;
    boolean restartbytime = false;
    boolean restartbyiter = false;
    boolean restartbyfitness = false;
    boolean reinittorestart = false;
    boolean pertbesttorestart = false;
    boolean pertcurtorestart = false;
    boolean dynparams = false;
    boolean adaptparams = false;
    boolean staticparams = false;
    boolean selfadaptparams = false;
    boolean dmabparams = false;
    public boolean immediatereward = false;
    public boolean delayedreward = false;
    public boolean dmabmx = false;
    public boolean mdpdmabmx = false;
    public boolean mdprlmx = false;
    public boolean rndmx = false;
    public boolean mxdiversity = false;
    boolean adaptstage = false;
    public boolean explorationstage = false;
    boolean nostage = false;
    boolean singlecursoln = false;
    boolean multicursoln = false;
    boolean mixcursoln = false;
    boolean singlecxsoln = false;
    boolean multicxsoln = false;
    boolean nocxsoln = false;
    boolean nolocalsearchphase = false;

    public double scalingFactor = -1;
    public double phThreshold = -1;
    public double timeWindowSize = -1;
    public double phTolerance = -1;

    public BasicGA_HHParams(String id) {
        setTest(id);
    }

    public BasicGA_HHParams(String id, double[] paramConfig) {
        setTest(id);
        setParams(paramConfig);
    }

    public static final String[] testIDs = {
            "controlled",

            "mixpoint",
            "singlepoint",
//            "multipoint",
//
            "iterphase",
//            "noiterphase",
//
//            "singlels",
//            "multils",
//
//            "rndheu",
//            "rwsheu",
//            "tnmtheu",
//
//            "tnmtpopeval",
//            "allpopeval",
//
//            "nolearn",
            "onlearn",
            "offlearn",
            "mixlearn",
//
//            "fitnessmeasure",
//            "improvemeasure",
//
//            "immediatereward",
//            "delayedreward",
//
            "tabuheu",
            "tabusoln",
//            "notabu",

            "stochasticaccept",
            "thresholdaccept",
            "basicaccept",
//            "allaccept",
//
            "thresholdrestart",
            "stochasticrestart",
//            "norestart",

//            "restartbytime",
//            "restartbyiter",
//            "restartbyfitness",
//
//            "reinittorestart",
//            "pertbesttorestart",
//            "pertcurtorestart",
//
            "dynparams",
            "adaptparams",
//            "staticparams",
            "selfadaptparams",
//            "dmabparams",
//
//            "dmabmx",
//            "mdpdmabmx",
//            "rndmx",
//
//            "adaptstage",
//            "nostage",
//
//            "singlecursoln",
//            "multicursoln",
//            "mixcursoln",
//
//            "singlecxsoln",
//            "multicxsoln",
//            "nocxsoln",
//
//            "optconfig",
    };

    public void setTest(String id) {
        switch (id) {
            case "controlled":
                break;
            case "mixpoint":
                mixpoint = true;
                break;
            case "singlepoint":
                singlepoint = true;
                break;
            case "multipoint":
                multipoint = true;
                break;
            case "iterphase":
                iterphase = true;
                break;
            case "noiterphase":
                noiterphase = true;
                break;
            case "singlels":
                singlels = true;
                iterphase = true;
                break;
            case "multils":
                multils = true;
                iterphase = true;
                break;
            case "rndheu":
                rndheu = true;
                break;
            case "rwsheu": // similar to case 14
                rwsheu = true;
                onlearn = true;
                break;
            case "tnmtheu":
                tnmtheu = true;
                onlearn = true;
                break;
            case "tnmtpopeval":
                tnmtpopeval = true;
                break;
            case "allpopeval":
                allpopeval = true;
                break;
            case "nolearn":
                nolearn = true;
                rndheu = true;
                break;
            case "onlearn": // similar to case 9
                onlearn = true;
                rwsheu = true;
                break;
            case "offlearn":
                offlearn = true;
                rndheu = true;
                break;
            case "mixlearn":
                mixlearn = true;
                rwsheu = true;
                break;
            case "fitnessmeasure":
                fitnessmeasure = true;
                onlearn = true;
                break;
            case "improvemeasure":
                improvemeasure = true;
                onlearn = true;
                break;
            case "tabuheu":
                tabuheu = true;
                iterphase = true;
                break;
            case "tabusoln":
                tabusoln = true;
                iterphase = true;
                break;
            case "notabu":
                notabu = true;
                iterphase = true;
                break;
            case "stochasticaccept":
                stochasticaccept = true;
                break;
            case "thresholdaccept":
                thresholdaccept = true;
                break;
            case "basicaccept":
                basicaccept = true;
                break;
            case "allaccept":
                allaccept = true;
                break;
            case "thresholdrestart":
                thresholdrestart = true;
                break;
            case "stochasticrestart":
                stochasticrestart = true;
                break;
            case "norestart":
                norestart = true;
                break;
            case "restartbytime":
                restartbytime = true;
                break;
            case "restartbyiter":
                restartbyiter = true;
                break;
            case "restartbyfitness":
                restartbyfitness = true;
                break;
            case "reinittorestart":
                reinittorestart = true;
                thresholdrestart = true;
                break;
            case "pertbesttorestart":
                pertbesttorestart = true;
                thresholdrestart = true;
                break;
            case "pertcurtorestart":
                pertcurtorestart = true;
                thresholdrestart = true;
                break;
            case "dynparams":
                dynparams = true;
                fitnessmeasure = true;
                immediatereward = true;
                break;
            case "adaptparams":
                adaptparams = true;
                fitnessmeasure = true;
                immediatereward = true;
                break;
            case "staticparams":
                staticparams = true;
                fitnessmeasure = true;
                immediatereward = true;
                break;
            case "selfadaptparams":
                selfadaptparams = true;
                fitnessmeasure = true;
                immediatereward = true;
                break;
            case "immediatereward":
                immediatereward = true;
                iterphase = true;
                onlearn = true;
                rwsheu = true;
                break;
            case "delayedreward":
                delayedreward = true;
                iterphase = true;
                onlearn = true;
                rwsheu = true;
                break;
            case "dmabparams":
                dmabparams = true;
                fitnessmeasure = true;
                immediatereward = true;
                break;
            case "dmabmx":
                dmabmx = true;
                fitnessmeasure = true;
                immediatereward = true;
                break;
            case "mdpdmabmx":
                mdpdmabmx = true;
                fitnessmeasure = true;
                immediatereward = true;
                break;
            case "rndmx":
                rndmx = true;
                break;
            case "adaptstage":
                adaptstage = true;
                break;
            case "nostage":
                nostage = true;
                break;
            case "singlecursoln":
                singlecursoln = true;
                break;
            case "multicursoln":
                multicursoln = true;
                break;
            case "mixcursoln":
                mixcursoln = true;
                break;
            case "singlecxsoln":
                singlecxsoln = true;
                break;
            case "multicxsoln":
                multicxsoln = true;
                break;
            case "nocxsoln":
                nocxsoln = true;
                break;
            case "optconfig":
                setOptConfig();
                break;
            case "opt-rndmx":
                setOptConfig();
                rndmx = true;
                dmabmx = false;
                mdpdmabmx = false;
                break;
            case "opt-dmabmx":
                setOptConfig();
                rndmx = false;
                dmabmx = true;
                mdpdmabmx = false;
                fitnessmeasure = true;
                immediatereward = true;
                break;
            case "opt-mdpdmabmx":
                setOptConfig();
                rndmx = false;
                dmabmx = false;
                mdpdmabmx = true;
                fitnessmeasure = true;
                immediatereward = true;
                break;
            case "opt-nostage":
                setOptConfig();
                nostage = true;
                adaptstage = false;
                break;
            case "opt-adaptstage":
                setOptConfig();
                nostage = false;
                adaptstage = true;
                break;
            case "opt-adaptparams":
                setOptConfig();
                dynparams = false;
                adaptparams = true;
                staticparams = false;
                selfadaptparams = false;
                dmabparams = false;
                fitnessmeasure = true;
                immediatereward = true;
                break;
            case "opt-dmabparams":
                setOptConfig();
                dynparams = false;
                adaptparams = false;
                staticparams = false;
                selfadaptparams = false;
                dmabparams = true;
                fitnessmeasure = true;
                immediatereward = true;
                break;
            case "opt-gmx":
                setOptConfig();
                rndmx = false;
                dmabmx = false;
                mdpdmabmx = true;
                fitnessmeasure = true;
                immediatereward = true;
                nostage = false;
                adaptstage = true;
                break;
            case "opt-gmx-2-foundbestmeasure":
                setOptConfig();
                rndmx = false;
                dmabmx = false;
                mdpdmabmx = true;
                fitnessmeasure = false;
                improvemeasure = false;
                foundbestmeasure = true;
                isUseUpdAlpha = false;
                rewardpenaltyupdscheme = false;
                rewardinactionupdscheme = false;
                rewardepsilonpenaltyupdscheme = false;
                immediatereward = true;
                delayedreward = false;
                nostage = false;
                adaptstage = true;
                break;
            case "opt-gmx-2-delayedreward":
                setOptConfig();
                rndmx = false;
                dmabmx = false;
                mdpdmabmx = true;
                fitnessmeasure = true;
                improvemeasure = false;
                foundbestmeasure = false;
                isUseUpdAlpha = false;
                rewardpenaltyupdscheme = false;
                rewardinactionupdscheme = false;
                rewardepsilonpenaltyupdscheme = false;
                immediatereward = false;
                delayedreward = true;
                nostage = false;
                adaptstage = true;
                break;
            case "opt-gmx-2-rewardinactionupd":
                setOptConfig();
                rndmx = false;
                dmabmx = false;
                mdpdmabmx = true;
                fitnessmeasure = true;
                improvemeasure = false;
                foundbestmeasure = false;
                isUseUpdAlpha = false;
                rewardpenaltyupdscheme = false;
                rewardinactionupdscheme = true;
                rewardepsilonpenaltyupdscheme = false;
                immediatereward = true;
                delayedreward = false;
                nostage = false;
                adaptstage = true;
                break;
            case "opt-gmx-2-explorationstage":
                setOptConfig();
                rndmx = false;
                dmabmx = false;
                mdpdmabmx = true;
                fitnessmeasure = true;
                improvemeasure = false;
                foundbestmeasure = false;
                isUseUpdAlpha = false;
                rewardpenaltyupdscheme = false;
                rewardinactionupdscheme = false;
                rewardepsilonpenaltyupdscheme = false;
                immediatereward = true;
                delayedreward = false;
                nostage = false;
                explorationstage = true;
                adaptstage = false;
                break;
            case "opt-gmx-2-combined-fitnessmeasure":
            	setOptGmx2();
                fitnessmeasure = true;
                improvemeasure = false;
                foundbestmeasure = false;
            	break;
            case "opt-gmx-2-combined-dmabparams":
            	setOptGmx2();
                dynparams = false;
                adaptparams = false;
                staticparams = false;
                selfadaptparams = false;
                dmabparams = true;
            	break;
            case "opt-gmx-2-combined-hillclimbls":
                setOptGmx2();
                hillclimbls = true;
                break;
            case "opt-gmx-2":
            case "opt-gmx-2-taguchi":
            case "opt-gmx-2-tuned":
            	setOptGmx2();
                hillclimbls = false;
            	break;
            case "optconfig-2":
                setOptGmx2();
                rndmx = true;
                dmabmx = false;
                mdprlmx = false;
                mdpdmabmx = false;
                hillclimbls = false;
                break;
            case "opt-dmabmx-2":
                setOptGmx2();
                rndmx = false;
                dmabmx = true;
                mdprlmx = false;
                mdpdmabmx = false;
                hillclimbls = false;
                break;
            case "opt-mdprlmx-2":
                setOptGmx2();
                rndmx = false;
                dmabmx = false;
                mdprlmx = true;
                mdpdmabmx = false;
                hillclimbls = false;
                break;
            case "optconfig-2-ls":
                setOptGmx2();
                rndmx = true;
                dmabmx = false;
                mdprlmx = false;
                mdpdmabmx = false;
                hillclimbls = true;
                break;
            case "opt-dmabmx-2-ls":
                setOptGmx2();
                rndmx = false;
                dmabmx = true;
                mdprlmx = false;
                mdpdmabmx = false;
                hillclimbls = true;
                break;
            case "opt-mdprlmx-2-ls":
                setOptGmx2();
                rndmx = false;
                dmabmx = false;
                mdprlmx = true;
                mdpdmabmx = false;
                hillclimbls = true;
                break;
            // opt-gmx-3
            case "optconfig-3-mxdiversity":
                setOptGmx2();
                rndmx = true;
                dmabmx = false;
                mdprlmx = false;
                mdpdmabmx = false;
                hillclimbls = false;
                mxdiversity = true;
                break;
            case "opt-gmx-3-mxdiversity":
                setOptGmx2();
                hillclimbls = false;
                mxdiversity = true;
                break;
            case "optconfig-3-stochasticaccept":
                setOptGmx2();
                rndmx = true;
                dmabmx = false;
                mdprlmx = false;
                mdpdmabmx = false;
                hillclimbls = false;
                mxdiversity = false;
                basicaccept = false;
                stochasticaccept = true;
                break;
            case "opt-gmx-3-stochasticaccept":
                setOptGmx2();
                hillclimbls = false;
                mxdiversity = false;
                basicaccept = false;
                stochasticaccept = true;
                break;
            case "optconfig-3-both":
                setOptGmx2();
                rndmx = true;
                dmabmx = false;
                mdprlmx = false;
                mdpdmabmx = false;
                hillclimbls = false;
                mxdiversity = true;
                basicaccept = false;
                stochasticaccept = true;
                break;
            case "opt-gmx-3-both":
                setOptGmx2();
                hillclimbls = false;
                mxdiversity = true;
                basicaccept = false;
                stochasticaccept = true;
                break;
            case "optconfig-3-profile":
                setOptGmx2();
                rndmx = true;
                dmabmx = false;
                mdprlmx = false;
                mdpdmabmx = false;
                hillclimbls = false;
                offlearngmxthree = true;
                break;
            case "opt-gmx-3-profile":
                setOptGmx2();
                hillclimbls = false;
                offlearngmxthree = true;
                break;
            // For MSSP testing
            case "opt-gmx-3-tnmtpopeval":
            	setOptGmx2();
                allpopeval = false;
                tnmtpopeval = true;
                hillclimbls = true;
                fitnessmeasure = false;
                improvemeasure = false;
                foundbestmeasure = true;
                mxdiversity = false;
                basicaccept = true;
                stochasticaccept = false;
                thresholdrestart = false;
                stochasticrestart = true;
                norestart = false;
            	break;
            case "opt-gmx-3-fitnessmeasure":
            	setOptGmx2();
                allpopeval = true;
                tnmtpopeval = false;
                hillclimbls = true;
                fitnessmeasure = true;
                improvemeasure = false;
                foundbestmeasure = false;
                mxdiversity = false;
                basicaccept = true;
                stochasticaccept = false;
                thresholdrestart = false;
                stochasticrestart = true;
                norestart = false;
            	break;
            case "opt-gmx-3-lsmxdiversity":
                setOptGmx2();
                allpopeval = true;
                tnmtpopeval = false;
                hillclimbls = true;
                fitnessmeasure = true;
                improvemeasure = false;
                foundbestmeasure = false;
                mxdiversity = true;
                basicaccept = true;
                stochasticaccept = false;
                thresholdrestart = false;
                stochasticrestart = true;
                norestart = false;
                break;
            case "opt-gmx-3-lsstochasticaccept":
                setOptGmx2();
                allpopeval = true;
                tnmtpopeval = false;
                hillclimbls = true;
                fitnessmeasure = true;
                improvemeasure = false;
                foundbestmeasure = false;
                mxdiversity = false;
                basicaccept = false;
                stochasticaccept = true;
                thresholdrestart = false;
                stochasticrestart = true;
                norestart = false;
                break;
            case "opt-gmx-3-norestart":
                setOptGmx2();
                allpopeval = true;
                tnmtpopeval = false;
                hillclimbls = true;
                fitnessmeasure = true;
                improvemeasure = false;
                foundbestmeasure = false;
                mxdiversity = false;
                basicaccept = false;
                stochasticaccept = true;
                thresholdrestart = false;
                stochasticrestart = false;
                norestart = true;
                break;
            // Setup for no local search phase
            case "optconfig-2-no-ls":
                setOptGmx2();
                setNoLsPhase();
                rndmx = true;
                dmabmx = false;
                mdprlmx = false;
                mdpdmabmx = false;
                break;
            case "opt-dmabmx-2-no-ls":
                setOptGmx2();
                setNoLsPhase();
                rndmx = false;
                dmabmx = true;
                mdprlmx = false;
                mdpdmabmx = false;
                break;
            case "opt-mdprlmx-2-no-ls":
                setOptGmx2();
                setNoLsPhase();
                rndmx = false;
                dmabmx = false;
                mdprlmx = true;
                mdpdmabmx = false;
                break;
            case "opt-gmx-2-tuned-no-ls":
                setOptGmx2();
                setNoLsPhase();
                rndmx = false;
                dmabmx = false;
                mdprlmx = false;
                mdpdmabmx = true;
                break;
        }
    }

    // Based on Pub-VE
    private void setOptConfig() {
        multipoint = true;
        iterphase = true;
        nolearn = true;
        rndheu = true;
        thresholdaccept = true;
        tabusoln = true;
        thresholdrestart = true;
        adaptparams = true;
        fitnessmeasure = true;
        immediatereward = true;
    }

    // Based on LEARN-IMPL (5 runs on SAT 5)
    private void setOptGmx2() {
    	 setOptConfig();
    	 nolearn = false;
         rndmx = false;
         dmabmx = false;
         mdprlmx = false;
         mdpdmabmx = true;
         fitnessmeasure = false;
         improvemeasure = false;
         foundbestmeasure = true;
         isUseUpdAlpha = false;
         rewardpenaltyupdscheme = false;
         rewardinactionupdscheme = true;
         rewardepsilonpenaltyupdscheme = false;
         immediatereward = false;
         delayedreward = true;
         nostage = false;
         adaptstage = false;
         explorationstage = true;
    }
    
    private void setNoLsPhase() {
        nolocalsearchphase = true;
        immediatereward = true;
        delayedreward = false;
        nostage = true;
        adaptstage = false;
        explorationstage = false;
    }

    public void setParams(double[] paramConfig) {
        if (paramConfig != null) {
            scalingFactor = paramConfig[DOE_DMABParams.SF_IDX];
            phThreshold = paramConfig[DOE_DMABParams.PH_TH_IDX];
            timeWindowSize = paramConfig[DOE_DMABParams.TW_SIZE_IDX];
            phTolerance = paramConfig[DOE_DMABParams.PH_TOL_IDX];
        }
    }
}
