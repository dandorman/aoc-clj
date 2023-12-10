(ns aoc.y2022.d16
  (:require
    [clojure.set :as set]
    [clojure.string :as str]))

(defn parse-line [line]
  (let [[_ id flow-rate exits] (re-matches #"Valve (.+) has flow rate=(\d+); tunnels? leads? to valves? (.+)" line)
        flow-rate (Long/parseLong flow-rate)
        exits (into #{} (str/split exits #", "))]
    [id {:id id :flow-rate flow-rate :exits exits}]))

(defn parse-input [input]
  (->> input
       str/split-lines
       (into {} (map parse-line))))

(defn go [{:keys [tunnels]} {:keys [location open-valves] :as path}]
  (let [{:keys [flow-rate exits]} (get tunnels location)
        {:keys [pressure] :as path} (cond-> path (:opening path) (-> (update :pressure + flow-rate)
                                                                     (update :open-valves conj location)))
        path (update path :total-pressure + pressure)]
    (if (or (zero? flow-rate) (contains? open-valves location) (:opening path))
      (let [path (cond-> path (:opening path) (dissoc :opening))
            paths' (map (partial assoc path :location) exits)]
        paths')
      (let [paths' (map (partial assoc path :location) exits)
            paths' (cond-> paths' (pos? flow-rate) (conj (assoc path :opening flow-rate)))]
        paths'))))

;; {{:open-valves #{} :opening-valves #{} :locations #{}} pressure}
;; start {{:open-valves #{} :opening-values #{} :locations {:player "AA"}} 0}
;; minute 01 {{:open-valves #{} :opening-valves #{} :locations {:player "DD"}} 0}
;; minute 02 {{:open-valves #{} :opening-valves #{"DD"} :locations {:player "DD"}} 0}
;; minute 03 {{:open-valves #{"DD"} :opening-valves #{} :locations {:player "CC"}} 20}
;; minute 04 {{:open-valves #{"DD"} :opening-valves #{} :locations {:player "BB"}} 40}
;; minute 05 {{:open-valves #{"DD"} :opening-valves #{"BB"} :locations {:player "BB"}} 60}
;; minute 06 {{:open-valves #{"BB" "DD"} :opening-valves #{} :locations {:player "AA"}} 93}

(defn compare-paths [a b]
  (compare [(:total-pressure b) (:pressure b) (:opening b)]
           [(:total-pressure a) (:pressure a) (:opening a)]))

(defn go-all [{:keys [paths] :as state}]
  (let [paths' (take 500 (sort compare-paths (mapcat (partial go state) paths)))]
    (assoc state :paths paths')))

(defn part-1 [input]
  (let [tunnels (parse-input input)
        state {:tunnels tunnels
               :paths [{:location "AA"
                        :open-valves #{}
                        :pressure 0
                        :total-pressure 0}]}]
    (->> state
         (iterate go-all)
         (drop 30)
         first
         :paths
         first
         :total-pressure)))

(merge-with #(if (< %1 %2) %2 %2) {:a 1} {:a 2 :b 3})

(defn woot [a b] (if (< a b) b a))

(defn homes [k v]
  (let []))

(defn handle-room [tunnels {:keys [open-valves opening-valves]}])

(defn step [tunnels {:keys [locations] :as state}]
  (reduce-kv (fn [v actor location]
               (let [next-locations (get-in tunnels [location :exits])]
                 (reduce (fn [v next-location]
                           (conj v (assoc-in state [:locations actor] next-location)))
                         v
                         next-locations)))
             []
             locations))

(set)

(defn sup [m k v]
  (reduce-kv (fn [m k v]
               (let []))
             m))

(defn part-1' [input]
  (let [tunnels (parse-input input)
        state {:tunnels tunnels
               :beans {{:locations {:player "AA"}
                        :open-valves #{}
                        :opening-values #{}} 0}}]
    (->> state
         (iterate go-all)
         (drop 30)
         first
         :paths
         first
         :total-pressure)))

(defn part-2 [input])

(comment
  (require '[aoc.util :as u])
  (require 'hashp.core)
  (let [tunnels (parse-input (u/input 2022 16 "example"))]
    (step tunnels {:locations {:player "AA"}
                   :open-values #{}
                   :opening-values #{}}))
  (part-1 (u/input 2022 16 #_"example")))
