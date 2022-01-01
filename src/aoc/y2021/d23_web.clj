(ns aoc.y2021.d23-web
  (:require [compojure.core :refer :all]
            [compojure.coercions :refer [as-int]]
            [hiccup.core :refer [html]]
            [hiccup.page :refer [html5]]
            [ring.adapter.jetty :refer [run-jetty]]
            [ring.middleware.params :refer [wrap-params]]
            [ring.middleware.reload :refer [wrap-reload]]
            [ring.util.response :as response]))

(def start [[\# \# \# \# \# \# \# \# \# \# \# \# \#]
            [\# \. \. \. \. \. \. \. \. \. \. \. \#]
            [\# \# \# \B \# \B \# \D \# \D \# \# \#]
            [nil nil \# \D \# \C \# \B \# \A \# nil nil]
            [nil nil \# \D \# \B \# \A \# \C \# nil nil]
            [nil nil \# \C \# \C \# \A \# \A \# nil nil]
            [nil nil \# \# \# \# \# \# \# \# \# nil nil]])

(comment
  (def start [[\# \# \# \# \# \# \# \# \# \# \# \# \#]
              [\# \. \. \. \. \. \. \. \. \. \. \. \#]
              [\# \# \# \B \# \C \# \B \# \D \# \# \#]
              [nil nil \# \D \# \C \# \B \# \A \# nil nil]
              [nil nil \# \D \# \B \# \A \# \C \# nil nil]
              [nil nil \# \A \# \D \# \C \# \A \# nil nil]
              [nil nil \# \# \# \# \# \# \# \# \# nil nil]]))

(def state (atom {:score 0
                  :moves []
                  :world start}))

(defn nbrs [world [row col]]
  [(get-in world [(dec row) col])
   (get-in world [(inc row) col])
   (get-in world [row (dec col)])
   (get-in world [row (inc col)])])

(defn render [{:keys [available-moves score selected world]}]
  (-> (html5
        (html
          [:h1 score]
          [:table
           (map-indexed
             (fn [r row]
               [:tr
                (map-indexed
                  (fn [c col]
                    [:td
                     (cond
                       (= selected [r c])
                       [:form {:method "post" :action "/deselect"}
                        [:button {:type "submit"} [:b col]]]

                       (and available-moves (available-moves [r c]))
                       [:form {:method "post" :action "/move"}
                        [:input {:type "hidden" :name "row" :value r}]
                        [:input {:type "hidden" :name "col" :value c}]
                        [:button {:type "submit"} col]]

                       (and (not selected)
                            (#{\A \B \C \D} col)
                            (some #{\.} (nbrs world [r c])))
                       [:form {:method "post" :action "/select"}
                        [:input {:type "hidden" :name "row" :value r}]
                        [:input {:type "hidden" :name "col" :value c}]
                        [:button {:type "submit"} col]]

                       :else
                       (and col [:button {:disabled true} col]))])
                  row)])
             world)]
          [:div
           [:form {:method "post" :action "/undo" :style "display: inline-block"}
            [:button {:type "submit"} "undo"]]
           [:form {:method "post" :action "/reset" :style "display: inline-block"}
            [:button {:type "submit"} "reset"]]]))
      (response/response)
      (response/header "content-type" "text/html")))

(defn path [[from-row from-col] [to-row to-col]]
  (let [up (for [r (range from-row 0 -1)]
             [r from-col])
        across (let [[start-col finish-col] (sort [from-col to-col])]
                 (for [c (range start-col (inc finish-col))]
                   [1 c]))
        down (for [r (range 1 (inc to-row))]
               [r to-col])]
    (disj (->> (concat up across down)
               (into #{}))
          [from-row from-col])))

(defroutes app
           (GET "/" []
             (render @state))

           (POST "/select" [row :<< as-int, col :<< as-int]
             (swap! state (fn [state]
                            (let [dots (for [r (range 1 6)
                                             c (range 1 12)
                                             :when (every? (fn [[r c]] (= \. (get-in state [:world r c])))
                                                           (path [row col] [r c]))]
                                         [r c])]
                              (-> state
                                  (assoc :selected [row col])
                                  (assoc :available-moves (into #{} dots))))))
             (response/redirect "/"))

           (POST "/deselect" []
             (swap! state (fn [state]
                            (-> state
                                (dissoc :selected)
                                (dissoc :available-moves))))
             (response/redirect "/"))

           (POST "/move" [row :<< as-int, col :<< as-int]
             (swap! state (fn [{[from-row from-col] :selected :as state}]
                            (let [path (path [from-row from-col] [row col])
                                  pod (get-in state [:world from-row from-col])]
                              (-> state
                                  (assoc-in [:world from-row from-col] \.)
                                  (assoc-in [:world row col] pod)
                                  (update :moves conj [[from-row from-col] [row col]])
                                  (update :score + (* (count path) ({\A 1 \B 10 \C 100 \D 1000} pod)))
                                  (dissoc :selected)
                                  (dissoc :available-moves)))))
             (response/redirect "/"))

           (POST "/undo" []
             (swap! state (fn [{moves :moves :as state}]
                            (let [[[to-row to-col :as to] [from-row from-col :as from]] (peek moves)
                                  path (path from to)
                                  pod (get-in state [:world from-row from-col])]
                              (-> state
                                  (assoc-in [:world from-row from-col] \.)
                                  (assoc-in [:world to-row to-col] pod)
                                  (update :score - (* (count path) ({\A 1 \B 10 \C 100 \D 1000} pod)))
                                  (update :moves pop)))))
             (response/redirect "/"))
           (POST "/reset" []
             (reset! state {:score 0 :moves [] :world start})
             (response/redirect "/")))

(defn -main []
  (run-jetty (-> app
                 wrap-params
                 wrap-reload)
             {:port 3000}))
