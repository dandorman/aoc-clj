(ns aoc.tasks
  (:require [babashka.fs :as fs]
            [comb.template :as template]))

(defn year+day
  ([]
   (let [now (java.time.LocalDateTime/now)
         hour (.getHour now)
         day (.getDayOfMonth now)
         day (cond-> day (<= 22 hour) inc)]
     (year+day (.getYear now) day)))
  ([day]
   (let [now (java.time.LocalDate/now)]
     (year+day (.getYear now) (Long/parseLong day))))
  ([year day]
   {:post [(let [[y d] %
                 current-year (.getYear (java.time.LocalDate/now))]
             (and (<= 2015 y current-year)
                  (<= 1 d 31)))]}
   (let [maybe-str->long #(cond-> % (string? %) Long/parseLong)
         year (maybe-str->long year)
         day (maybe-str->long day)]
     [year day])))

(defn scaffold [args]
  (let [[year day] (apply year+day args)
        resource-dir (format "resources/%d/%02d" year day)
        src-dir (format "src/aoc/y%d" year)
        test-dir (format "test/aoc/y%d" year)
        make-file (fn [path f]
                    (if-not (fs/exists? path)
                      (do
                        (println "Creating file" path)
                        (f path))
                      (binding [*out* *err*]
                        (println (format "Skipping file '%s' (already exists)" path)))))
        make-template (fn [output-path template-path]
                        (make-file
                          output-path
                          (fn [path]
                            (spit path (template/eval (slurp template-path) {:year year :day day})))))]
    ; directories
    (doseq [dir [resource-dir src-dir test-dir]]
      (println "Creating directory" dir)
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
      "resources/test.clj.comb")
    (println "Done.")))
