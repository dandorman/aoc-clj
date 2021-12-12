(ns aoc.y2021.d12
  (:require [clojure.string :as str]
            [net.cgrand.xforms :as x]))

(defn parse-input [input]
  (->> input
       str/split-lines
       (reduce (fn [m line]
                 (let [[a b] (str/split line #"-")]
                   (cond-> m
                           (not= "start" b) (update a (fnil conj []) b)
                           (not= "start" a) (update b (fnil conj []) a))))
               {})))

(defn small-cave? [cave]
  (and (= (str/lower-case cave) cave)
       (not= "end" cave)))

(defn at-end? [path]
  (= "end" (-> path :path peek)))

(defn paths
  ([graph step-fn]
   (paths graph step-fn [{:path ["start"] :caves #{}}] []))
  ([graph step-fn active complete]
   (if (seq active)
     (let [active (mapcat (partial step-fn graph) active)
           {active false at-end true} (group-by at-end? active)
           complete (into complete (map :path) at-end)]
       (recur graph step-fn active complete))
     complete)))

(defn paths
  ([graph step-fn]
   (paths graph step-fn [{:path ["start"] :caves #{}}] []))
  ([graph step-fn active complete]
   (if (seq active)
     (let [{active false at-end true} (into {}
                                            (comp
                                              (mapcat (partial step-fn graph))
                                              (x/by-key at-end? (x/into [])))
                                            active)
           complete (into complete (map :path) at-end)]
       (recur graph step-fn active complete))
     complete)))

(defn solve [step-fn]
  (fn [input]
    (-> input
        parse-input
        (paths step-fn)
        count)))

(defn small-caves-once [graph path]
  (let [from (peek (:path path))
        tos (remove (:caves path) (get graph from))]
    (map #(-> path
              (update :path conj %)
              (cond-> (small-cave? %) (update :caves conj %)))
         tos)))

(def part-1 (solve small-caves-once))

(defn small-caves-twice [graph path]
  (let [from (peek (:path path))
        tos (get graph from)]
    (keep (fn [to]
            (if (small-cave? to)
              (if ((:caves path) to)
                (when-not (:exempt? path)
                  (-> path
                      (update :path conj to)
                      (assoc :exempt? true)))
                (-> path
                    (update :path conj to)
                    (update :caves conj to)))
              (update path :path conj to)))
          tos)))

(def part-2 (solve small-caves-twice))