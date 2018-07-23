package main;

import com.opencsv.CSVReader;
import ec.EvolutionState;
import ec.Individual;
import ec.gp.GPIndividual;
import ec.gp.GPProblem;
import ec.gp.koza.KozaFitness;
import ec.simple.SimpleProblemForm;
import ec.util.Parameter;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;

public class VMCreationProblem extends GPProblem implements SimpleProblemForm{
    public static final String P_DATA = "data";
    public static double PMCPU;
    public static double PMMEM;
    public static double PMENERGY;
    public static final String P_FILE = "file";

    private String testCasePath;
    private String osPath;
    private String vmConfigPath;
    private String osProPath;
    private String benchmarkPath;
    private String initEnvPath;


    // A list of containers
    public ArrayList<ArrayList<Double[]>> inputX = new ArrayList<ArrayList<Double[]>>();

    // A list of candidate VMs, each vm has an array which includes its CPU and Mem capacity
    public ArrayList<Double[]> vmTypeList = new ArrayList<Double[]>();

    // An array of OS probability
    public ArrayList<Double> OSPro = new ArrayList<Double>();

    // An array of benchmark accumulated energy
    public ArrayList<Double> benchmark = new ArrayList<Double>();


    // A List for collecting CPU requirement
    public ArrayList<Double> cpuReq = new ArrayList<>();

    // A List for collecting MEM requirement
    public ArrayList<Double> memReq = new ArrayList<>();


    // Initialization data
    ArrayList <ArrayList> initPM;
    ArrayList <ArrayList> initVM;
    ArrayList <ArrayList> initOS;
    ArrayList <ArrayList> initContainer;


    public static double VMCPUOverheadRate;
    public static double VMMemOverhead;

    public double containerCPU;
    public double containerMem;
    public int containerOS;
    public double containerOSPro;

    // cpu and mem mode
    public int interval;
    public double cpuMode;
    public double memMode;
    public Double[] cpuBounds;
    public Double[] memBounds;
    public int[] cpuFreq;
    public int[] memFreq;

    // cpu and mem median
    public double CoCpuMedian = 0;
    public double CoMemMedian = 0;

    // normalized cpu and mem median
    public double normalizedCoCpuMedian = 0;
    public double normalizedCoMemMedian = 0;

    // maximum and minimum of cpu and memory
    public double maxCpu = 0;
    public double minCpu = -1;

    public double maxMem = 0;
    public double minMem = -1;

    // normalized maximum and minimum of cpu and memory
    public double normalizedMaxCpu = 0;
    public double normalizedMinCpu = -1;

    public double normalizedMaxMem = 0;
    public double normalizedMinMem = -1;


    public double normalizedContainerCPU;
    public double normalizedContainerMem;
    public double normalizedVMCPUCapcity;
    public double normalizedVMMemCapcity;


    public double currentPMCPUremain;
    public double currentPMMemremain;

    public double currentVMCPUCapacity;
    public double currentVMMemCapacity;

    public double normalizedVMCPUOverhead;

//    public double currentPMCPUusage;
//    public double currentPMMemusage;

    private double k;

    private int start;
    private int end;

    public void setup(final EvolutionState state, final Parameter base){

        // very important
        super.setup(state, base);
        if (!(input instanceof DoubleData)){
            state.output.fatal("GPData class must subclasses from " + DoubleData.class,
                    base.push(P_DATA), null);
        }


        Parameter pmCPUP = new Parameter("PMCPU");
        Parameter pmMemP = new Parameter("PMMEM");
        Parameter pmEnergyP = new Parameter("PMENERGY");
        Parameter vmCPUOverheadRateP = new Parameter("VMCPUOverheadRate");
        Parameter vmMemOverheadP = new Parameter("VMMemOverhead");
        Parameter kP = new Parameter("k");
        Parameter readFileStartFromP = new Parameter("readFileStartFrom");
        Parameter readFileEndP = new Parameter("readFileEnd");
        Parameter testCasePathP = new Parameter("testCasePath");
        Parameter osPathP = new Parameter("osPath");
        Parameter vmConfigPathP = new Parameter("vmConfigPath");
        Parameter osProP = new Parameter("osProPath");
        Parameter benchPath = new Parameter("benchmarkPath");
        Parameter envPath = new Parameter("initEnvPath");


        PMCPU = state.parameters.getDouble(pmCPUP, null);
        PMMEM = state.parameters.getDouble(pmMemP, null);
        PMENERGY = state.parameters.getDouble(pmEnergyP, null);
        VMCPUOverheadRate = state.parameters.getDouble(vmCPUOverheadRateP, null);
        VMMemOverhead = state.parameters.getDouble(vmMemOverheadP, null);

        k = state.parameters.getDouble(kP, null);
        start = state.parameters.getInt(readFileStartFromP, null);
        end = state.parameters.getInt(readFileEndP, null);

        testCasePath = state.parameters.getString(testCasePathP, null);
        osPath = state.parameters.getString(osPathP, null);
        vmConfigPath = state.parameters.getString(vmConfigPathP, null);
        osProPath = state.parameters.getString(osProP, null);
        benchmarkPath = state.parameters.getString(benchPath, null);
        initEnvPath =  state.parameters.getString(envPath, null);


        readEnvData();
//        readBenchmark();
        readFromFiles(start, end - 1);
        readVMConfig();
        readOSPro();
        initialMode();
//        InputStream item = state.parameters.getResource(base.push(P_FILE), null);
    }

    private void readEnvData(){
        ReadConfigures readEnvConfig = new ReadConfigures();

        initPM = readEnvConfig.testCases(initEnvPath, "pm", start, end);
        initVM = readEnvConfig.testCases(initEnvPath, "vm", start, end);
        initOS = readEnvConfig.testCases(initEnvPath, "os", start, end);
        initContainer = readEnvConfig.testCases(initEnvPath, "container", start, end);


//        System.out.println("initPM.size() = " + initPM.size());
//        for(int i = 0; i < initPM.size(); i++){
//            ArrayList<Double[]> pmlist = initPM.get(i);
//            System.out.println("pmlist.size() = " + pmlist.size());
//            for(int j = 0; j < pmlist.size(); j++){
//                Double[] vms = pmlist.get(j);
//                System.out.println("vms.length = " + vms.length);
//            }
//        }


//        for(int i = 0; i < initVM.size(); i++){
//            ArrayList<Double[]> conInvm = initVM.get(i);
//            for(int j = 0; j < conInvm.size(); j++){
//                Double[] containers = conInvm.get(j);
//                System.out.println("containers.length() = " + containers.length);
//            }
//        }


    }




    /**
     * @return the largest VM's index in vmTypeList
     */
    private Integer LargestCreatioin(){
        Integer choosedVM = null;
        choosedVM = vmTypeList.size() - 1;
        return choosedVM;
    }

    /**
     * Use GP to evolve a heuristic to choose different size of VM
     * @param state
     * @param ind
     * @param threadnum
     * @return
     */
    private Integer EvolveCreationMethod(
                                final EvolutionState state,
                                final Individual ind,
                                final int threadnum){

        Integer choosedVM = null;
        double vmScore = 0;
        DoubleData input = (DoubleData) (this.input);


        // Loop throughout the VM types
        for(int vmTypeCount = 0; vmTypeCount < vmTypeList.size(); ++vmTypeCount){
            currentVMCPUCapacity = vmTypeList.get(vmTypeCount)[0];
            currentVMMemCapacity = vmTypeList.get(vmTypeCount)[1];
            containerOSPro = OSPro.get(containerOS - 1);


            // Calculate the resource that one container needed
            double cpuNeeded = containerCPU + VMCPUOverheadRate * currentVMCPUCapacity;
            double memNeeded = containerMem + VMMemOverhead;

            // If the vm does not have enough resources, just skip
            // Filter out the invalid solution
            if(vmTypeList.get(vmTypeCount)[0] < cpuNeeded
                    || vmTypeList.get(vmTypeCount)[1] < memNeeded){
                continue;
            }


            // Normalization according to PM's size
            normalizedContainerCPU = containerCPU / PMCPU;
            normalizedContainerMem = containerMem / PMMEM;
            normalizedVMCPUCapcity = currentVMCPUCapacity / PMCPU;
            normalizedVMMemCapcity = currentVMMemCapacity / PMMEM;
            normalizedVMCPUOverhead = currentVMCPUCapacity * VMCPUOverheadRate / PMCPU;




            // Evaluate the GP rule
            ((GPIndividual) ind).trees[0].child.eval(
                    state, threadnum, input, stack, (GPIndividual) ind, this);

            // If this is the first time evaluation or found a better VM
            if(choosedVM == null || vmScore < input.x){
                choosedVM = vmTypeCount;
                vmScore = input.x;
            } // end if
        }
        return choosedVM;

    }


    private Integer VMCreation(
                            final EvolutionState state,
                            final Individual ind,
                            final int threadnum){

        Integer choosedVM = null;
        choosedVM = LargestCreatioin();
//        choosedVM = EvolveCreationMethod(state, ind, threadnum);
        return choosedVM;
    }



    private Double EvolveSelectionMethod(
            final EvolutionState state,
            final Individual ind,
            final int threadnum,
            double vmCPUremain,
            double vmMEMremain,
            double vmCPUCapacity,
            double vmMemCapcacity){

        DoubleData input = (DoubleData) (this.input);

        // The resource is normalized by the PM's capacity.
        normalizedVMCPUCapcity = vmCPUremain / PMCPU;
        normalizedVMMemCapcity = vmMEMremain / PMMEM;
        normalizedContainerCPU = containerCPU / PMCPU;
        normalizedContainerMem = containerMem / PMMEM;
        normalizedVMCPUOverhead = vmCPUCapacity * VMCPUOverheadRate / PMCPU;

        // Evaluate the GP rule
        ((GPIndividual) ind).trees[0].child.eval(
                state, threadnum, input, stack, (GPIndividual) ind, this);


        return input.x;
    }


    /**
     *
     * @param vmResourceList A list of vm remain resources
     * @param containerCPU The container required CPU
     * @param containerMem The container required Memory
     * @return The index of the VM in the vmReseourceList
     */
    private Integer VMSelection(
                            final EvolutionState state,
                            final Individual ind,
                            final int  threadnum,
                            ArrayList<Double[]> vmResourceList,
                            Double containerCPU,
                            Double containerMem,
                            int containerOS){
        Integer choosedVM = null;
        Double BestScore = null;

        // Loop through the VMs in the existing VM list
        for (int vmCount = 0; vmCount < vmResourceList.size(); ++vmCount) {

            // Get the remaining VM resources and OS
            double vmCPUremain = vmResourceList.get(vmCount)[0];
            double vmMemremain = vmResourceList.get(vmCount)[1];
            int vmOS = vmResourceList.get(vmCount)[2].intValue();


            // If the remaining resource is enough for the container
            // And the OS is compatiable
            if (vmCPUremain > containerCPU && vmMemremain > containerMem && vmOS == containerOS) {


                // Currently we hard-code BestFit inside the VM selection method
                // Notice that, the selection of VM does not take consideration of OS. We have filtered them out.
                // @Warning we might change it to GPHH later
//                Double vmScore = BestFit(
//                                        vmCPUremain,
//                                        vmMemremain,
//                                        containerCPU,
//                                        containerMem,
//                                        vmResourceList.get(vmCount)[0],
//                                        vmResourceList.get(vmCount)[1]);

                Double vmScore = EvolveSelectionMethod(
                                                state,
                                                ind,
                                                threadnum,
                                                vmCPUremain,
                                                vmMemremain,
                                                vmResourceList.get(vmCount)[0], vmResourceList.get(vmCount)[1]);
                // Penalize if the vmScore is negative
//                if(vmScore < 0) vmScore = 1000.0;

                // Core of BestFit, score the bigger the better
                if (choosedVM == null || vmScore > BestScore) {
                    choosedVM = vmCount;
                    BestScore = vmScore;
                }

            } // End if
        } // End for loop through the VMs in the existing VM list
        return choosedVM;

    }

    /**
     * Calculate a score for a bin, currently, we use the sub method
     * @param binCPU
     * @param binMem
     * @param itemCPU
     * @param itemMem
     * @param maxCpu The configuration CPU
     * @param maxMem The configuration Memory
     * @return A score for this bin
     */
    private double BestFit(Double binCPU, Double binMem, Double itemCPU, Double itemMem, Double maxCpu, Double maxMem){
        double score = 0;
        // First step, normalize cpu and mem
        // Second step, score = |cpu - mem|

        // We use the (residual resources) / total resource, to normalize
        double normalizedCPU = (binCPU - itemCPU) / maxCpu;
        double normalizedMem = (binMem - itemMem) / maxMem;



        // We want to have a positive value
        if(normalizedCPU > normalizedMem)
            score = normalizedCPU - normalizedMem;
        else
            score = normalizedMem - normalizedCPU;


        return score;
    }


    /**
     * VMAllocation allocates a VM to a PM
     * @param pmResourceList is a list of remaining resources of PM, not the acutal used resources
     * @param VMCPUCapacity the cpu capacity of a VM
     * @param VMMemCapacity the memory capacity of a VM
     * @return an index of a PM
     */
    private Integer VMAllocation(ArrayList<Double[]> pmResourceList, double VMCPUCapacity, double VMMemCapacity){
        Integer choosedPM = null;
        Double BestScore = null;

        // Loop through the PMs in the existing PM list
        for(int pmCount = 0; pmCount < pmResourceList.size(); ++pmCount){
            double pmCPUremain = pmResourceList.get(pmCount)[0];
            double pmMemremain = pmResourceList.get(pmCount)[1];

            // If the remaining resource is enough for the container
            if (pmCPUremain > VMCPUCapacity && pmMemremain > VMMemCapacity) {
                // We also hard-coded the Best Fit for choosing a PM using the remaining resources of PMs
                // This is acutally Sub Rule
                Double pmScore = BestFit(
                        pmCPUremain,
                        pmMemremain,
                        VMCPUCapacity,
                        VMMemCapacity,
                        PMCPU,PMMEM);

                // BestFit core, score the smaller the better
                if (choosedPM == null || pmScore < BestScore) {
                    choosedPM = pmCount;
                    BestScore = pmScore;
                }
            } // End if
        }

        return choosedPM;
    }

    /**
     * Read benchmark dataset from path
     */
    private void readBenchmark(){
        try {
            Reader reader = Files.newBufferedReader(Paths.get(benchmarkPath));
            CSVReader csvReader = new CSVReader(reader);
            String[] nextRecord;
            while((nextRecord = csvReader.readNext()) != null){
                Double accEng = Double.parseDouble(nextRecord[0]);
                benchmark.add(accEng);
            }
        } catch (IOException e1){
            e1.printStackTrace();
        }
    }

    private void initializeDataCenter(int testCase,
                                      ArrayList<Double[]> pmResourceList,
                                      ArrayList<Double[]> pmActualUsageList,
                                      ArrayList<Double[]> vmResourceList,
                                      HashMap<Integer, Integer> VMPMMapping,
                                      HashMap<Integer, Integer> VMIndexTypeMapping){

        ArrayList<Double[]> initPmList = initPM.get(testCase);
        ArrayList<Double[]> initVmList = initVM.get(testCase);
        ArrayList<Double[]> containerList = initContainer.get(testCase);
        ArrayList<Double[]> osList = initOS.get(testCase);
//        System.out.println("osList.size() = " + osList.size());


//        System.out.println("testCase = " + testCase);
        int globalVMCounter = 0;
        // for each PM
//        System.out.println("initPmList.size() = " + initPmList.size());
        for(int i = 0; i < initPmList.size(); i++){

            // Get the VMs of this PM
            Double[] vms = initPmList.get(i);
//            System.out.println("vms.length = " + vms.length);

            // Create a new PM
            pmResourceList.add(new Double[]{
                    PMCPU,
                    PMMEM });

            pmActualUsageList.add(new Double[]{
                    PMCPU,
                    PMMEM
            });

            // for this each VM in this PM
            for(int vmCounter = 0; vmCounter < vms.length; vmCounter++){

                // Get the type of this VM
                int vmType = vms[vmCounter].intValue() - 1;
//                System.out.println("vmType = " + vmType);
//                System.out.println("vmResourceList.size() = " + vmResourceList.size());

//                System.out.println("osList.size() = " + osList.size());

                // Get the OS type
                Double[] os = osList.get(vmCounter + globalVMCounter);
//                System.out.println("os = " + os[0]);

                // Create this VM
                vmResourceList.add(new Double[]{
                        vmTypeList.get(vmType)[0] - vmTypeList.get(vmType)[0] * VMCPUOverheadRate,
                        vmTypeList.get(vmType)[1] - VMMemOverhead,
                        new Double(os[0])
                });


                // get the containers allocated on this VM
                Double[] containers = initVmList.get(vmCounter + globalVMCounter);
//                System.out.println("containers.length = " + containers.length);

                // Allocate the VM to this PM
                int pmIndex = pmResourceList.size() - 1;
                pmResourceList.set(pmIndex, new Double[]{
                        PMCPU - vmTypeList.get(vmType)[0],
                        PMMEM - vmTypeList.get(vmType)[1]
                });
//                System.out.println("pmResourceList.size() = " + pmResourceList.size());

                // Add the Actual usage to the PM
                // Here, we must consider the overhead
                pmActualUsageList.set(pmIndex, new Double[]{
                        PMCPU - vmTypeList.get(vmType)[0] * VMCPUOverheadRate,
                        PMMEM - VMMemOverhead
                });

                // Map the VM to the PM

                VMPMMapping.put(vmCounter + globalVMCounter, pmIndex);

                // for each container
                for(int conContainer = containers[0].intValue() - 1;
                    conContainer < containers[containers.length - 1].intValue();
                    ++conContainer){
//                    System.out.println("conContainer = " + conContainer);
                    // Get the container's cpu and memory
                    Double[] cpuMem = containerList.get(conContainer);

                    // Add cpu and mem to the collection list
//                    cpuReq.add(cpuMem[0]);
//                    memReq.add(cpuMem[1]);


                    //Create this container
//                    Container container = new Container(cpuMem[0], cpuMem[1], os[0].intValue(), conContainer);
                    // get the lefted resources of this VM
                    int index = vmResourceList.size() - 1;
//                    System.out.println("index = " + index);
                    Double[] vmCPUMEM = vmResourceList.get(index);
//                    System.out.println("vmCPUMEM[0] = " + vmCPUMEM[0]);
//                    System.out.println("vmCPUMEM[1] = " + vmCPUMEM[1]);

                    // update the vm
                    vmResourceList.set(index, new Double[] {
                            vmCPUMEM[0] - cpuMem[0],
                            vmCPUMEM[1] - cpuMem[1],
                            new Double(os[0])
                    });

                    // Whenever we create a new VM, map its index in the VMResourceList to its type for future purpose
                    VMIndexTypeMapping.put(vmResourceList.size(), vmType);

                    // Add the Actual usage to the PM
                    // Here, we must consider the overhead
//                    int pmIndex = pmActualUsageList.size() - 1;
                    Double[] pmCPUMEM = pmActualUsageList.get(index);

                    // update the pm
                    pmActualUsageList.set(pmIndex, new Double[]{
                            pmCPUMEM[0] - cpuMem[0],
                            pmCPUMEM[1] - cpuMem[1]
                    });


//                    vm.addContainer(container);
                } // Finish allocate containers to VMs



                // add this vm to the data center vm list
//                this.vmList.add(vm);

                // We map VM ID and its index in the vmList
//                VMIDtoListIndex.put(vm.getID(), this.vmList.size() - 1);

            } // End  of each VM
            // we must update the globalVMCounter
            globalVMCounter += vms.length;

            // add this pm to the data center pm list
//            this.pmList.add(pm);
//            PMIDtoListIndex.put(pm.getID(), this.pmList.size() - 1);
        } // End of each PM

        //calculate Energy consumption, not acculated...
//        updateAccumulatedEnergy();

        // save the current energy consumption
//        monitor.addEnergy(calEnergy());


//        for(int i = 0; i < pmActualUsageList.size(); i++){
//            System.out.print("pm " + i + ": ");
//            Double[] cpuMem = pmActualUsageList.get(i);
//            System.out.println("cpu_unused = " + cpuMem[0] + ", mem_unused = " + cpuMem[1]);
//        }



        double energy = energyCalculation(pmActualUsageList);
//        System.out.println("Energy After initialiazation = " + energy);
    }


    private void initialMode(){

        // define intervals
        interval = 20;

        // find the maximum and minimum value of CPU and memory
        Double maxCpu = PMCPU;
        Double minCpu = 0.0;

        Double maxMem = PMMEM;
        Double minMem = 0.0;

        cpuBounds = new Double[interval + 1];
        memBounds = new Double[interval + 1];

        Double cpuIncrement = (maxCpu - minCpu) / interval;
        Double memIncrement = (maxMem - minMem) / interval;

        // store the boundaries of interval in the arrays
        cpuBounds[0] = minCpu;
        cpuBounds[interval] = maxCpu;
        memBounds[0] = minMem;
        memBounds[interval] = maxMem;

        for(int i = 1; i < interval; ++i){
            cpuBounds[i] = cpuBounds[i - 1] + cpuIncrement;
            memBounds[i] = memBounds[i - 1] + memIncrement;
        }

        cpuFreq = new int[interval];
        memFreq = new int[interval];
        Arrays.fill(cpuFreq, 0);
        Arrays.fill(memFreq, 0);

    }
    private void updateMode(){

        // Count the frequency of cpu and memory in those intervals
        for(int i = 0; i < interval; i++){
            double lowerBound = cpuBounds[i];
            double upperBound = cpuBounds[i + 1];
            if(containerCPU >= lowerBound && containerCPU <= upperBound){
                cpuFreq[i] += 1;
            }
        }

        for(int i = 0; i < interval; i++){
            double lowerBound = memBounds[i];
            double upperBound = memBounds[i + 1];
            if(containerMem >= lowerBound && containerMem <= upperBound){
                memFreq[i] += 1;
            }
        }

        // find the most frequent index
        int maxFreqCpu = 0;
        int maxCpuIndex = 0;

        int maxFreqMem = 0;
        int maxMemIndex = 0;

        for(int i = 0; i < interval; i++){
            if(maxFreqCpu < cpuFreq[i]) {
                maxFreqCpu = cpuFreq[i];
                maxCpuIndex = i;
            }

            if(maxFreqMem < memFreq[i]) {
                maxFreqMem = memFreq[i];
                maxMemIndex = i;
            }
        }

        // calculate the mode for cpu and memory
        cpuMode = (cpuBounds[maxCpuIndex] + cpuBounds[maxCpuIndex + 1]) / 2;
        memMode = (memBounds[maxMemIndex] + memBounds[maxMemIndex + 1]) / 2;
    }


    private void updateMedian(ArrayList<Double> cpuList, ArrayList<Double> memList){
        if(cpuList.size() == 0){
            cpuList.add(containerCPU);
            memList.add(containerMem);
            return;
        }

        // insert to the list
        for(int i = 0; i < cpuList.size(); ++i){
            if(containerCPU <= cpuList.get(i)){
                cpuList.add(i, containerCPU);
                break;
            } else if(containerCPU > cpuList.get(i) && i == cpuList.size() - 1){
                cpuList.add(containerCPU);
                break;
            }
        }

        for(int i = 0; i < memList.size() - 1; ++i){
            if(containerMem <= memList.get(i)){
                memList.add(i, containerMem);
                break;
            } else if(containerMem > memList.get(i) && i == memList.size() - 1){
                memList.add(containerMem);
                break;
            }
        }

        // update the median value
        if(cpuList.size() % 2 == 0){
            CoCpuMedian = (cpuList.get(cpuList.size() / 2 - 1) + cpuList.get(cpuList.size() /  2)) / 2;
        } else{
            CoCpuMedian = cpuList.get((int) Math.floor(cpuList.size() / 2.0));
        }

        if(memList.size() % 2 == 0){
            CoMemMedian = (memList.get(memList.size() / 2 - 1) + memList.get(memList.size() /  2)) / 2;
        } else{
            CoMemMedian = memList.get((int) Math.floor(memList.size() / 2.0));
        }

        normalizedCoCpuMedian = CoCpuMedian / PMCPU;
        normalizedCoMemMedian = CoMemMedian / PMMEM;

    }
    private void updateMaxMinCpuMem(){
        if(maxCpu == 0) {
            maxCpu = containerCPU;
        } else if(maxCpu < containerCPU){
            maxCpu = containerCPU;
        }

        if(maxMem == 0) {
            maxMem = containerMem;
        } else if(maxMem < containerMem){
            maxMem = containerMem;
        }

        if(minCpu == -1) {
            minCpu = containerCPU;
        } else if(minCpu > containerCPU){
            minCpu = containerCPU;
        }

        if(minMem == -1) {
            minMem = containerMem;
        } else if(minMem > containerMem){
            maxMem = containerMem;
        }

        normalizedMinCpu = minCpu / PMCPU;
        normalizedMaxCpu = maxCpu / PMCPU;
        normalizedMaxMem = maxMem / PMMEM;
        normalizedMinMem = minMem / PMMEM;

    }

    /**
     * This is the main loop
     * @param state
     * @param ind
     * @param subpopulation
     * @param threadnum
     */
    public void evaluate(final EvolutionState state,
                         final Individual ind,
                         final int subpopulation,
                         final int threadnum) {
        if (!ind.evaluated) { // Don't bother re-evaluating


            // initialize the resource lists
            ArrayList<Double> resultList = new ArrayList<Double>();
            ArrayList<Double> comparedResultList = new ArrayList<Double>();




            // Loop through the testCases
            for (int testCase = 0; testCase <= end - start - 1; ++testCase) {


                ArrayList<Double[]> pmResourceList = new ArrayList<Double[]>();
                ArrayList<Double[]> pmActualUsageList = new ArrayList<Double[]>();
                ArrayList<Double[]> vmResourceList = new ArrayList<Double[]>();
//            ArrayList<ArrayList<Integer>> pmVMList = new ArrayList<ArrayList<Integer>>();
                HashMap<Integer, Integer> VMPMMapping = new HashMap<>();
                HashMap<Integer, Integer> VMIndexTypeMapping = new HashMap<>();

                // Initialize data center
                initializeDataCenter(testCase,
                                    pmResourceList,
                                    pmActualUsageList,
                                    vmResourceList,
                                    VMPMMapping,
                                    VMIndexTypeMapping);

                // Get all the containers
                ArrayList<Double[]> containers= inputX.get(testCase);

                // the total energy
                Double Energy = 0.0;



                // Start simulation
                for(int containerCount = 0; containerCount < containers.size(); ++containerCount) {

                    ArrayList<Double> cpuList = new ArrayList<Double>();
                    ArrayList<Double> memList = new ArrayList<Double>();

                    containerCPU = containers.get(containerCount)[0];
                    containerMem = containers.get(containerCount)[1];
                    containerOS = containers.get(containerCount)[2].intValue();


                    // Find the maximum and minimum value for cpu and memory in the container history
//                    updateMaxMinCpuMem();

                    // Update the median value
//                    updateMedian(cpuList, memList);

                    // Calculate the mode for cpu and memory
                    updateMode();



                    Integer choosedVM = null;
                    DoubleData input = (DoubleData) (this.input);
                    Integer BestVM = null;
//                    double vmScore = 0;


                    // We first try to choose an existing VM
                    choosedVM = VMSelection(
                            state,
                            ind,
                            threadnum,
                            vmResourceList,
                            containerCPU,
                            containerMem,
                            containerOS);

                    // If there is no existing VM, we try to create a new one
                    if (choosedVM == null) {

                        // Use the creation rule to choose a type of VM
                        choosedVM = VMCreation(state, ind, threadnum);



                        // Subtract the container resources from the VM
                        vmResourceList.add(new Double[]{
                                vmTypeList.get(choosedVM)[0] - containerCPU - vmTypeList.get(choosedVM)[0] * VMCPUOverheadRate,
                                vmTypeList.get(choosedVM)[1] - containerMem - VMMemOverhead,
                                new Double(containerOS)
                        });

                        // Whenever we create a new VM, map its index in the VMResourceList to its type for future purpose
                        VMIndexTypeMapping.put(vmResourceList.size(), choosedVM);

                        // After creating a VM, we will choose a PM to allocate
                        // We only care about the size of VM
                        Integer choosedPM = VMAllocation(pmResourceList,
                                vmTypeList.get(choosedVM)[0],
                                vmTypeList.get(choosedVM)[1]);

                        // If we cannot choose a PM
                        if (choosedPM == null) {

                            // Add the VM to the PM
                            // We don't need to consider the overhead here.
                            pmResourceList.add(new Double[]{
                                    PMCPU - vmTypeList.get(choosedVM)[0],
                                    PMMEM - vmTypeList.get(choosedVM)[1]
                            });

                            // Add the Actual usage to the PM
                            // Here, we must consider the overhead
                            pmActualUsageList.add(new Double[]{
                                    PMCPU - containerCPU - vmTypeList.get(choosedVM)[0] * VMCPUOverheadRate,
                                    PMMEM - containerMem - VMMemOverhead
                            });

                            // Map the VM to the PM
                            VMPMMapping.put(vmResourceList.size() - 1, pmResourceList.size() - 1);


                            // If there is an existing PM, we allocate it to an existing PM
                        } else {

                            currentPMCPUremain = pmResourceList.get(choosedPM)[0] - vmTypeList.get(choosedVM)[0];
                            currentPMMemremain = pmResourceList.get(choosedPM)[1] - vmTypeList.get(choosedVM)[1];



                            // update the PM resources
                            // pm resources - vm size
                            pmResourceList.set(choosedPM, new Double[]{
                                    currentPMCPUremain,
                                    currentPMMemremain
                            });

                            // update the actual resources
                            // Actual usage - container required - vm overhead
                            pmActualUsageList.set(choosedPM, new Double[] {
                                    pmActualUsageList.get(choosedPM)[0] - containerCPU - vmTypeList.get(choosedVM)[0] * VMCPUOverheadRate,
                                    pmActualUsageList.get(choosedPM)[1] - containerMem - VMMemOverhead
                            });

                            // Map the VM to the PM
                            VMPMMapping.put(vmResourceList.size() - 1, choosedPM);

                        } // End of allocating a VM to an existing PM

                        // Choosed a VM, now we can allocate the container
                        // We need to update the actual usage of PM
                    } else {

                        // update the VM resources
                        vmResourceList.set(choosedVM, new Double[]{
                                vmResourceList.get(choosedVM)[0] - containerCPU,
                                vmResourceList.get(choosedVM)[1] - containerMem,
                                new Double(containerOS)
                        });

                        // Find the pmIndex in the mapping
                        int pmIndex = VMPMMapping.get(choosedVM);

                        // update the PM actual resources
                        pmActualUsageList.set(pmIndex, new Double[]{
                                pmActualUsageList.get(pmIndex)[0] - containerCPU,
                                pmActualUsageList.get(pmIndex)[1] - containerMem
                        });

                    } // End Else


                    // After each allocation of container, we evaluate the energy in the datacenter
                    // And add up the energy consumption to calculate the area under the curve
                    double increment = energyCalculation(pmActualUsageList);
                    Energy += increment;
//                    System.out.println("increment = " + increment);


                } // End one testCase

                // clean the max/min
                maxCpu = 0;
                minCpu = -1;
                maxMem = 0;
                minMem = -1;

                normalizedMaxCpu = 0;
                normalizedMinCpu = -1;
                normalizedMaxMem = 0;
                normalizedMinMem = -1;


                // calculate the average increase of allocating a container for a taskCase,
                // We want to minimize this value
//                System.out.println("Energy / containers.size() = " + Energy / containers.size());
                comparedResultList.add(Energy);
//                System.out.println("energy - sub = " + (Energy - benchmark.get(testCase)));
                resultList.add(Energy / containers.size());
            } // End all testCases

            // For the fitness value, we temporarily use the average energy as the fitness value
            KozaFitness f = (KozaFitness) ind.fitness;
            double aveFit = 0;
            for(int i = 0; i < resultList.size(); ++i){
                aveFit += resultList.get(i);
            }
            aveFit /= resultList.size();
//            System.out.println("aveFit = " + aveFit);

            f.setStandardizedFitness(state, aveFit);
//            f.hits =
//
//             set the evaluation state to true
            ind.evaluated = true;
        }
    }

    /**
     * Calculate the energy consumption using the following equation:
     * Energy = k * MaxEnergy + (1 - k)  * MaxEnergy * utilization_of_a_PM
     * @param pmActualUsageList
     * @return the energy consumption
     */
    private Double energyCalculation(ArrayList<Double[]> pmActualUsageList){
        Double energy = 0.0;
        for(int i = 0; i < pmActualUsageList.size(); i++){
            energy += ((PMCPU - pmActualUsageList.get(i)[0]) / PMCPU) * PMENERGY * (1 - k) + k * PMENERGY;
        }
        return energy;
    }

    // we read containers from file
    public void readFromFiles(int start, int end){

        for(int i = start; i <= end; ++i){
            String path = testCasePath + i + ".csv";
            String pathOS = osPath + i + ".csv";
            inputX.add(readFromFile(path, pathOS));
        }

    }

    public void readVMConfig(){
        try {
            Reader reader = Files.newBufferedReader(Paths.get(vmConfigPath));
            CSVReader csvReader = new CSVReader(reader);
            String[] nextRecord;
            while((nextRecord = csvReader.readNext()) != null){
                Double[] vm = new Double[2];
                vm[0] = Double.parseDouble(nextRecord[0]);
                vm[1] = Double.parseDouble(nextRecord[1]);
                vmTypeList.add(vm);
            }
        } catch (IOException e1){
            e1.printStackTrace();
        }
    }

    public void readOSPro(){
        try {
            Reader reader = Files.newBufferedReader(Paths.get(osProPath));
            CSVReader csvReader = new CSVReader(reader);
            String[] nextRecord;
            while((nextRecord = csvReader.readNext()) != null){
                Double pro;
                pro = Double.parseDouble(nextRecord[0]);
                OSPro.add(pro);
            }
        } catch (IOException e1){
            e1.printStackTrace();
        }
    }



    // Read two column from the testCase file
    public ArrayList<Double[]> readFromFile(String path, String osPath){
        ArrayList<Double[]> data = new ArrayList<Double[]>();
        try {
            Reader reader = Files.newBufferedReader(Paths.get(path));
            Reader readerOS = Files.newBufferedReader(Paths.get(osPath));
            CSVReader csvReader = new CSVReader(reader);
            CSVReader csvReaderOS = new CSVReader(readerOS);
            String[] nextRecord;
            String[] nextRecordOS;
            while((nextRecord = csvReader.readNext()) != null && (nextRecordOS = csvReaderOS.readNext()) != null){
                // [0] is for cpu, [1] is for mem
                Double[] container = new Double[3];
                container[0] = Double.parseDouble(nextRecord[0]);
                container[1] = Double.parseDouble(nextRecord[1]);
                container[2] = Double.parseDouble(nextRecordOS[0]);
                data.add(container);
            }
        } catch (IOException e1){
            e1.printStackTrace();
        }
        return data;
    }

}
// The code is too damn long