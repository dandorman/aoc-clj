(ns aoc.y2019.d02
  (:require
    [aoc.y2019.intcode :as intcode]
    [clojure.edn :as edn]))

(defn parse-input [input]
  (edn/read-string (str \[ input \])))

(defn part-1 [input]
  (let [program (parse-input input)
        program (-> program (assoc 1 12) (assoc 2 2))]
    (first (intcode/execute program))))

(defn part-2 [input]
  (let [program (parse-input input)]
    (first
      (for [noun (range 100)
            verb (range 100)
            :let [program (-> program (assoc 1 noun) (assoc 2 verb))
                  result (first (intcode/execute program))]
            :when (= result 19690720)]
        (+ (* 100 noun) verb)))))
