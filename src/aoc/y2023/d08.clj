(ns aoc.y2023.d08
  (:require
    [clojure.math.numeric-tower :refer [lcm]]
    [clojure.string :as str]))

(defn parse-node [line]
  (let [[_ node left right] (re-matches #"(.{3}) = \((.{3}), (.{3})\)" line)]
    [node {\L left \R right}]))

(defn parse-input [input]
  (let [[instructions _ & nodes] (str/split-lines input)
        nodes (into {} (map parse-node) nodes)]
    {:instructions instructions
     :nodes nodes}))

(defn step [{[instruction & rst] :instructions :keys [node nodes] :as state}]
  (-> state
      (assoc :node (get-in nodes [node instruction]))
      (update :steps (fnil inc 0))
      (assoc :instructions rst)))

(defn part-1 [input]
  (let [state (-> input
                  parse-input
                  (assoc :node "AAA")
                  (update :instructions cycle))]
    (loop [state state
           steps 0]
      (if (= (:node state) "ZZZ")
        steps
        (recur (step state) (inc steps))))))

(defn part-2 [input]
  (let [state (-> input
                  parse-input
                  (update :instructions cycle))
        starting-nodes (into [] (filter #(str/ends-with? % "A")) (-> state :nodes keys))
        steps (mapv (fn [node]
                      (let [state (-> state (assoc :node node))]
                        (->> state
                             (iterate step)
                             (drop-while #(not (str/ends-with? (:node %) "Z")))
                             first
                             :steps)))
                    starting-nodes)]
    (reduce lcm steps)))
