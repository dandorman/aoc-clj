(ns aoc.y2024.d07
  (:require
    [clojure.string :as str]))

(defn parse-line [line]
  (map ^[String] Long/parseLong (re-seq #"\d+" line)))

(defn parse-input [input]
  (->> input
       str/split-lines
       (mapv parse-line)))

(defn solvable? [operators solution current [operand & operands]]
  (cond
    (nil? operand)
    (= current solution)

    (< solution current)
    false

    :else
    (some #(solvable? operators solution (% current operand) operands) operators)))

(defn solve [operators input]
  (let [equations (parse-input input)]
    (transduce
      (comp
        (filter (fn [[solution & [current & operands]]]
                  (solvable? operators solution current operands)))
        (map first))
      +
      equations)))

(def part-1 (partial solve [#(* %1 %2) #(+ %1 %2)]))

(def part-2 (partial solve [#(* %1 %2)
                            #(+ %1 %2)
                            #(Long/parseLong (str %1 %2))]))
