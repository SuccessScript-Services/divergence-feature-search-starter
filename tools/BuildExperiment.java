// Writes the team's Weka Experimenter setup, "Divergence feature search.exp", as it was before
// this task: 10 x 10-fold cross-validation of NaiveBayes on the feature search's output file
// (data/runs_top50.arff), with results going to results.arff.
//
//   W=/Applications/weka-3.8.7.app/Contents
//   $W/runtime/Contents/Home/bin/java -cp $W/app/weka.jar tools/BuildExperiment.java "$PWD"
//
// data/runs_top50.arff itself was made from data/runs_all.arff with Weka's supervised
// AttributeSelection filter (CorrelationAttributeEval + Ranker -N 50), run once on all 200 runs;
// Weka records that filter in the file's relation name.
import weka.experiment.*;
import weka.classifiers.Classifier;
import weka.classifiers.bayes.NaiveBayes;
import javax.swing.DefaultListModel;
import java.beans.PropertyDescriptor;
import java.io.File;

public class BuildExperiment {
  public static void main(String[] args) throws Exception {
    String repo = args[0];
    Experiment exp = new Experiment();

    CrossValidationResultProducer cv = new CrossValidationResultProducer();
    cv.setNumFolds(10);
    ClassifierSplitEvaluator se = new ClassifierSplitEvaluator();
    se.setClassifier(new NaiveBayes());
    cv.setSplitEvaluator(se);
    exp.setResultProducer(cv);

    InstancesResultListener results = new InstancesResultListener();
    results.setOutputFile(new File(repo, "results.arff"));
    exp.setResultListener(results);
    exp.setRunLower(1);
    exp.setRunUpper(10);

    DefaultListModel<File> datasets = new DefaultListModel<>();
    datasets.addElement(new File(repo, "data/runs_top50.arff"));
    exp.setDatasets(datasets);

    // The same structure the Experimenter's Simple mode writes, so it opens there.
    exp.setPropertyPath(new PropertyNode[]{
      new PropertyNode(se, new PropertyDescriptor("splitEvaluator", CrossValidationResultProducer.class),
                       CrossValidationResultProducer.class),
      new PropertyNode(se.getClassifier(), new PropertyDescriptor("classifier", ClassifierSplitEvaluator.class),
                       ClassifierSplitEvaluator.class)
    });
    exp.setPropertyArray(new Classifier[]{ new NaiveBayes() });
    exp.setUsePropertyIterator(true);

    String out = new File(repo, "Divergence feature search.exp").getPath();
    Experiment.write(out, exp);
    System.out.println("saved " + out);
  }
}
