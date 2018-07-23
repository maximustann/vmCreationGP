package main;

import ec.Evolve;

public class Main {
    public static void main(String[] args){
        String pathToFiles = "/local/scratch/tanboxi/VMCreationGP/";
        int numberOfRuns = 30;

        // Set up the parameters. Include the parameter settings, output file names,
        // and output form
        String[] runConfig = new String[]{
                Evolve.A_FILE, "src/params/VMCreationProblem.params",
                "-p", ("stat.file=$" + pathToFiles + "out.stat"),
                "-p", ("jobs=" + numberOfRuns),
//                "-p", ("gp.tree.print-style=latex"),
                "-p", ("gp.tree.print-style=lisp")
        };
        Evolve.main(runConfig);
    }
}
