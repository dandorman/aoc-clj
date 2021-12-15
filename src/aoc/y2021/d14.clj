(ns aoc.y2021.d14
  (:require [clojure.string :as str]))

(defn parse-input [input]
  (let [[polymer _ & rules] (str/split-lines input)
        polymer (vec polymer)
        rules (reduce (fn [m line]
                        (let [[pair insertion] (str/split line #" -> ")]
                          (assoc m (seq pair) (first insertion))))
                      {}
                      rules)]
    {:polymer polymer :rules rules}))

(defn step [rule->letter rule->rules {:keys [letter->count rule->count]}]
  (reduce-kv (fn [result rule count]
               (let [[rule-a rule-b] (get rule->rules rule)]
                 (-> result
                     (update-in [:letter->count (get rule->letter rule)] (fnil + 0) count)
                     (update-in [:rule->count rule-a] (fnil + 0) count)
                     (update-in [:rule->count rule-b] (fnil + 0) count))))
             {:letter->count letter->count
              :rule->count {}}
             rule->count))

(defn max-minus-min [letter->count]
  (let [[min max] (apply (juxt min max) (vals letter->count))]
    (- max min)))

(defn solve [steps input]
  (let [{:keys [polymer rules]} (parse-input input)
        rule->rules (reduce-kv (fn [m [a b :as rule] c]
                                 (assoc m rule [(list a c) (list c b)]))
                               {}
                               rules)]
    (->> {:letter->count (frequencies polymer)
          :rule->count (frequencies (partition 2 1 polymer))}
         (iterate (partial step rules rule->rules))
         (drop steps)
         first
         :letter->count
         max-minus-min)))

(def part-1 (partial solve 10))

(def part-2 (partial solve 40))
