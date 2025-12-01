(ns aoc.y2023.d19
  (:require
    [aoc.util :as u]
    [clojure.edn :as edn]
    [clojure.string :as str]))

(defn parse-rule-step [step-str]
  (let [[condition rule] (str/split step-str #":")]
    (if rule
      (let [[_ attr op threshold] (re-matches #"([xmas])([><])(\d+)" condition)]
        {:attr (keyword attr) :op (keyword op) :threshold (Long/parseLong threshold) :rule (keyword rule)})
      {:rule (keyword condition)})))

(defn parse-rule [rule-str]
  (let [[_ rule-name rules] (re-matches #"(\w+)\{(.+)\}" rule-str)]
    [(keyword rule-name) (map parse-rule-step (str/split rules #","))]))

(defn parse-part [part-str]
  (->> (str/replace part-str #"=" " ")
       edn/read-string
       (reduce-kv #(assoc %1 (keyword %2) %3) {})))

(defn parse-input [input]
  (let [[rules parts] (u/contiguous-lines input)
        rules (mapv parse-rule rules)
        parts (mapv parse-part parts)]
    {:rules (into {} rules)
     :parts parts}))

(defn step-part [{:keys [attr op threshold rule]} part]
  (if-let [part-attr (get part attr)]
    (case op
      :<
      (when (< part-attr threshold) rule)
      :>
      (when (< threshold part-attr) rule))
    rule))

(defn rule-part [steps part]
  (reduce (fn [_ step]
            (when-let [next-rule (step-part step part)]
              (reduced next-rule)))
          nil
          steps))

(defn accepted? [rules part]
  (loop [rule-id :in]
    (let [rule-id' (rule-part (get rules rule-id) part)]
      (case rule-id'
        :A true
        :R false
        (recur rule-id')))))

(defn part-1 [input]
  (let [{:keys [rules parts]} (parse-input input)]
    (transduce (comp
                 (filter (partial accepted? rules))
                 (map #(apply + (vals %))))
               +
               parts)))

(defn part-2 [input])

(comment
  (require 'hashp.core)
  (require '[aoc.util :as u])
  (let [in (u/input 2023 19 "example")]
    (part-1 in)))
