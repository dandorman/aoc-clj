(ns aoc.y2019.d02
  (:require
    [aoc.y2019.intcode :as intcode]))

(defn part-1 [input]
  (let [program (intcode/parse-input input)
        program (-> program (assoc 1 12) (assoc 2 2))]
    (-> program
        intcode/execute
        :program
        (get 0))))

(defn part-2 [input]
  (let [program (intcode/parse-input input)]
    (first
      (for [noun (range 100)
            verb (range 100)
            :let [program (-> program (assoc 1 noun) (assoc 2 verb))
                  result (-> program intcode/execute :program (get 0))]
            :when (= result 19690720)]
        (+ (* 100 noun) verb)))))
