(ns aoc.y2022.d19
  (:require
    [clojure.set :as set]
    [clojure.string :as str]))

(defn parse-blueprint [line]
  (let [[_ & costs] (->> line
                         (re-seq #"\d+")
                         (map #(Long/parseLong %)))
        [ore-ore-cost clay-ore-cost obsidian-ore-cost obsidian-clay-cost geode-ore-cost geode-obsidian-cost] costs]
    {:ore {:ore ore-ore-cost}
     :clay {:ore clay-ore-cost}
     :obsidian {:ore obsidian-ore-cost
                :clay obsidian-clay-cost}
     :geode {:ore geode-ore-cost
             :obsidian geode-obsidian-cost}}))

(defn parse-input [input]
  (->> input
       str/split-lines
       (map parse-blueprint)))

(defn build-robot [{:keys [blueprint] :as state} robot-type]
  (reduce (fn [s [resource required]]
            (update-in s [:resources resource] - required))
          state
          (get blueprint robot-type)))

(defn available-robots [{:keys [blueprint] :as state}]
  (keep (fn [[robot-type required-resources]]
          (when (every? (fn [[resource required]] (<= required (get-in state [:resources resource] 0))) required-resources)
            (-> state
                (build-robot robot-type)
                (update-in [:new-robots robot-type] (fnil inc 0)))))
        blueprint))

(defn collect-resources [{:keys [robots] :as state}]
  (reduce (fn [s resource]
            (update-in s [:resources resource] (fnil + 0) (get robots resource 0)))
          state
          [:ore :clay :obsidian :geode]))

(defn ready-robots [{:keys [new-robots] :as state}]
  (-> state
      (update :robots #(merge-with + % new-robots))
      (dissoc :new-robots)))

(defn step [state]
  (into #{}
        (comp
          (map collect-resources)
          (map ready-robots))
        (-> state available-robots (conj state))))

(defn prune [states]
  (let [robots->states (group-by :robots states)
        robots->state (update-vals
                        robots->states
                        #(->> %
                              #_(sort-by (comp (juxt :ore :clay :obsidian :geode) :resources))
                              (sort-by (comp (juxt :geode :obsidian :clay :ore) :resources))
                              last))]
    (->> robots->state vals (into #{}))))

(defn step-all [states]
  (prune (transduce (map step) set/union states)))

(defn run [idx blueprint]
  #_(println (inc idx) blueprint)
  (->> [{:robots {:ore 1} :blueprint blueprint}]
       (iterate step-all)
       (drop 24)
       first
       (map #(get-in % [:resources :geode]))
       (apply max)
       (* (inc idx))))

(defn part-1 [input]
  (->> input
       parse-input
       (transduce
         (map-indexed run)
         +)))

(defn part-2 [input])

(comment
  (require '[clj-async-profiler.core :as prof])
  (prof/serve-ui 8080)
  (require '[aoc.util :as u])
  ; 879 is too low
  (part-1 (u/input 2022 19 #_"example"))
  (->> {:robots {:ore 1} :blueprint {:ore {:ore 2}, :clay {:ore 3}, :obsidian {:ore 3, :clay 8}, :geode {:ore 3, :obsidian 12}}}
       vector
       (iterate step-all)
       (drop 20)
       first
       (map #(dissoc % :blueprint))
       #_(map #(get-in % [:resources :geode]))
       #_(apply max)))


