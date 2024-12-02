(ns aoc.tasks
  (:require [babashka.fs :as fs]
            [comb.template :as template]))

(defn scaffold [[year day]]
  (let [[year day] (if (nil? day)
                     [(.getYear (java.time.LocalDate/now))
                      (Long/parseLong year)]
                     [(Long/parseLong year)
                      (Long/parseLong day)])
        resource-dir (format "resources/%d/%02d" year day)
        src-dir (format "src/aoc/y%d" year)
        test-dir (format "test/aoc/y%d" year)
        make-file (fn [path f]
                    (if-not (fs/exists? path)
                      (f path)
                      (binding [*out* *err*]
                        (println (format "Skipping file '%s' (already exists)" path)))))
        make-template (fn [output-path template-path]
                        (make-file
                          output-path
                          (fn [path]
                            (spit path (template/eval (slurp template-path) {:year year :day day})))))]
    ; directories
    (doseq [dir [resource-dir src-dir test-dir]]
      (fs/create-dirs dir))
    ; input files
    (doseq [filename ["example" "input"]]
      (make-file
        (str resource-dir fs/file-separator filename)
        fs/create-file))
    ; source
    (make-template
      (str src-dir fs/file-separator (format "d%02d.clj" day))
      "resources/src.clj.comb")
    ; tests
    (make-template
      (str test-dir fs/file-separator (format "d%02d_test.clj" day))
      "resources/test.clj.comb")))
