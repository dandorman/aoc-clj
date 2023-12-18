(ns aoc.y2023.d15
  (:require
    [clojure.string :as str]))

(defn parse-input [input]
  (-> input str/trim-newline (str/split #",")))

(defn hash-code [s]
  (loop [code 0
         [c & s'] s]
    (if c
      (let [i (int c)]
        (recur (mod (* (+ code i) 17) 256)
               s'))
      code)))

(defn part-1 [input]
  (->> input
       parse-input
       (transduce (map hash-code) +)))

(defn parse-step [step]
  (let [[_ label operation focal-length] (re-matches #"(\w+)(=|-)(\d+)?" step)
        focal-length (some-> focal-length (Long/parseLong))
        code (hash-code label)]
    (case operation
      "-" [:dissoc code label]
      "=" [:assoc code [label focal-length]]
      (assert false (format "unrecognized operation: %s" operation)))))

(defn parse-steps [steps]
  (mapv parse-step steps))

(defmulti process-step (fn [_ [operation _ & _]] operation))

(defmethod process-step :assoc [m [_ code [label focal-length]]]
  (update m code (fnil assoc (array-map)) label focal-length))

(defmethod process-step :dissoc [m [_ code label]]
  (update m code dissoc label))

(defn focusing-power* [box idx [_ focal-length]]
  (* (inc box)
     (inc idx)
     focal-length))

(defn focusing-power [[box values]]
  (transduce
    (map-indexed (partial focusing-power* box))
    +
    values))

(defn part-2 [input]
  (->> input
       parse-input
       parse-steps
       (reduce process-step {})
       (transduce (map focusing-power) +)))

(comment
  (require 'hashp.core)
  (require '[aoc.util :as u])
  (let [in (u/input 2023 15 #_"example")]
    (part-2 in)))
