(ns aoc.y2023.d09
  (:require
    [clojure.edn :as edn]
    [clojure.string :as str]))

(defn parse-input [input]
  (mapv #(edn/read-string (format "[%s]" %)) (str/split-lines input)))

(defn reduce-change [change]
  (->> change
       (iterate
         (comp
           (partial mapv (fn [[a b]] (- b a)))
           (partial partition 2 1)))
       (take-while (complement (partial every? zero?)))))

(defn predicted-value [reduced-change]
  (reduce (fn [predicted values]
            (let [prev (peek values)]
              (+ prev predicted)))
          0
          (reverse reduced-change)))

(defn part-1 [input]
  (let [changes (parse-input input)]
    (transduce (map (comp predicted-value reduce-change)) + changes)))

(defn predicted-history [reduced-change]
  (reduce (fn [predicted values]
            (let [prev (first values)]
              (- prev predicted)))
          0
          (reverse reduced-change)))

(defn part-2 [input]
  (let [changes (parse-input input)]
    (transduce (map (comp predicted-history reduce-change)) + changes)))
